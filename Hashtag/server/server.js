import http from "node:http";

const port = Number(process.env.PORT || 8080);
const graphVersion = process.env.GRAPH_API_VERSION;
const igUserId = process.env.IG_USER_ID;
const accessToken = process.env.IG_ACCESS_TOKEN;

function json(res, status, body) {
  res.writeHead(status, {
    "content-type": "application/json; charset=utf-8",
    "cache-control": "no-store",
    "x-content-type-options": "nosniff"
  });
  res.end(JSON.stringify(body));
}

async function graphGet(path, params = {}) {
  const url = new URL(`https://graph.facebook.com/${graphVersion}/${path}`);
  for (const [key, value] of Object.entries(params)) url.searchParams.set(key, value);
  const response = await fetch(url, {
    headers: { Authorization: `Bearer ${accessToken}`, Accept: "application/json" },
    signal: AbortSignal.timeout(12000)
  });
  const payload = await response.json().catch(() => ({}));
  if (!response.ok) {
    const error = payload?.error || {};
    const limited = response.status === 429 || error.code === 4 || error.code === 17 || error.code === 32;
    const err = new Error(limited ? "Meta API rate limit reached" : "Meta API request failed");
    err.status = limited ? 429 : (response.status === 401 || response.status === 403 ? 403 : 502);
    throw err;
  }
  return payload;
}

const rateBuckets = new Map();
const server = http.createServer(async (req, res) => {
  const url = new URL(req.url || "/", `http://${req.headers.host || "localhost"}`);

  const now = Date.now();
  const clientKey = req.socket.remoteAddress || "unknown";
  const bucket = rateBuckets.get(clientKey) || { start: now, count: 0 };
  if (now - bucket.start >= 60_000) {
    bucket.start = now;
    bucket.count = 0;
  }
  bucket.count += 1;
  rateBuckets.set(clientKey, bucket);
  if (rateBuckets.size > 5000) {
    for (const [key, value] of rateBuckets) if (now - value.start > 120_000) rateBuckets.delete(key);
  }
  if (bucket.count > 20) {
    res.setHeader("retry-after", "60");
    return json(res, 429, { error: "client_rate_limited" });
  }

  if (req.method !== "GET" || url.pathname !== "/v1/hashtag") {
    return json(res, 404, { error: "not_found" });
  }
  if (!graphVersion || !igUserId || !accessToken) {
    return json(res, 503, { error: "server_not_configured" });
  }

  const tag = (url.searchParams.get("tag") || "").replace(/^#/, "").trim();
  if (!/^[A-Za-z0-9_.]{1,100}$/.test(tag)) {
    return json(res, 400, { error: "invalid_hashtag" });
  }

  try {
    const search = await graphGet(`${igUserId}/ig_hashtag_search`, {
      user_id: igUserId,
      q: tag
    });
    const hashtagId = search?.data?.[0]?.id;
    if (!hashtagId) return json(res, 200, { items: [] });

    const media = await graphGet(`${hashtagId}/recent_media`, {
      user_id: igUserId,
      fields: "id,caption,media_type,media_url,permalink,timestamp",
      limit: "25"
    });

    const items = (Array.isArray(media?.data) ? media.data : [])
      .filter(item => typeof item.permalink === "string" &&
        item.permalink.startsWith("https://www.instagram.com/"))
      .map(item => ({
        media_type: item.media_type || "MEDIA",
        caption: String(item.caption || "").slice(0, 500),
        media_url: item.media_url || "",
        permalink: item.permalink
      }));

    return json(res, 200, { items });
  } catch (error) {
    const status = Number(error?.status || 502);
    return json(res, status, {
      error: status === 429 ? "rate_limited" :
        status === 403 ? "permission_denied" : "upstream_unavailable"
    });
  }
});

server.listen(port, () => {
  console.log(`Hashtag API listening on ${port}`);
});

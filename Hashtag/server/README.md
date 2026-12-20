# Hashtag API server (Node.js)

This is a small server-side adapter for Meta's official Instagram API.
It deliberately does not scrape Instagram pages, reuse browser cookies, rotate
proxies, or retry rate-limit failures.

## Required environment

- `IG_USER_ID`: Instagram professional account ID connected to the Meta app.
- `IG_ACCESS_TOKEN`: server-side access token with the required approved permissions.
- `GRAPH_API_VERSION`: Graph API version enabled for your Meta app (for example, the version shown in your Meta app dashboard).
- `PORT`: optional, defaults to 8080.

Never put the access token in the Android app, source control, or client-visible config.

## Run

```bash
npm install
IG_USER_ID=... IG_ACCESS_TOKEN=... GRAPH_API_VERSION=vXX.X npm start
```

Serve this behind HTTPS in production. Configure Android with
`-PhashtagApiBaseUrl=https://your-domain.example`.

## Endpoint

`GET /v1/hashtag?tag=tatil`

The server calls Meta's official `ig_hashtag_search` endpoint, then
`{hashtag-id}/recent_media`. The result is limited to at most 25 items per
request. Meta's permissions, supported media, availability, and rate limits
apply; this is not a way to enumerate all Instagram posts.

HTTP 429/Meta rate-limit errors are returned as 429 without automatic retries.

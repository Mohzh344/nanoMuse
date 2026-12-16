package io.github.nanomuse.ui.connectors

import com.openminis.app.R

/**
 * nanoMuse: the brand mark for each connector, so the list shows Notion's N,
 * Linear's slash, Jira's mark and the rest instead of a coloured letter tile.
 *
 * The artwork is a single-colour silhouette (see res/drawable/nm_brand_*.xml)
 * tinted white or black against the brand's own colour, which is how the
 * launcher-style tiles in his Muse reference read. Marks come from Simple Icons
 * (CC0 1.0) and, where Simple Icons no longer ships a logo, from
 * gilbarbara/logos; both are recorded in THIRD_PARTY_NOTICES.md. A connector
 * with no mark in either set falls back to the letter tile. Three marks are
 * deliberately left out: Slack's and monday's multi-path logos collapse into a
 * blank silhouette when flattened to one colour, and HubSpot's Simple Icons path
 * is too fine to read at 20dp, so all three keep the letter.
 */
object ConnectorIcons {
    private val marks: Map<String, Int> = mapOf(
        "notion" to R.drawable.nm_brand_notion,
        "linear" to R.drawable.nm_brand_linear,
        "atlassian" to R.drawable.nm_brand_atlassian,
        "asana" to R.drawable.nm_brand_asana,
        "clickup" to R.drawable.nm_brand_clickup,
        "todoist" to R.drawable.nm_brand_todoist,
        "airtable" to R.drawable.nm_brand_airtable,
        "close" to R.drawable.nm_brand_close,
        "intercom" to R.drawable.nm_brand_intercom,
        "calcom" to R.drawable.nm_brand_calcom,
        "discord" to R.drawable.nm_brand_discord,
        "github" to R.drawable.nm_brand_github,
        "gitlab" to R.drawable.nm_brand_gitlab,
        "sentry" to R.drawable.nm_brand_sentry,
        "vercel" to R.drawable.nm_brand_vercel,
        "netlify" to R.drawable.nm_brand_netlify,
        "railway" to R.drawable.nm_brand_railway,
        "render" to R.drawable.nm_brand_render,
        "heroku" to R.drawable.nm_brand_heroku,
        "digitalocean" to R.drawable.nm_brand_digitalocean,
        "buildkite" to R.drawable.nm_brand_buildkite,
        "bitrise" to R.drawable.nm_brand_bitrise,
        "postman" to R.drawable.nm_brand_postman,
        "stytch" to R.drawable.nm_brand_stytch,
        "pagerduty" to R.drawable.nm_brand_pagerduty,
        "cf-bindings" to R.drawable.nm_brand_cf_bindings,
        "cf-observability" to R.drawable.nm_brand_cf_observability,
        "cf-radar" to R.drawable.nm_brand_cf_radar,
        "cf-browser" to R.drawable.nm_brand_cf_browser,
        "cf-docs" to R.drawable.nm_brand_cf_docs,
        "mslearn" to R.drawable.nm_brand_mslearn,
        "supabase" to R.drawable.nm_brand_supabase,
        "neon" to R.drawable.nm_brand_neon,
        "prisma" to R.drawable.nm_brand_prisma,
        "algolia" to R.drawable.nm_brand_algolia,
        "figma" to R.drawable.nm_brand_figma,
        "miro" to R.drawable.nm_brand_miro,
        "webflow" to R.drawable.nm_brand_webflow,
        "wix" to R.drawable.nm_brand_wix,
        "stripe" to R.drawable.nm_brand_stripe,
        "quickbooks" to R.drawable.nm_brand_quickbooks,
        "paypal" to R.drawable.nm_brand_paypal,
        "square" to R.drawable.nm_brand_square,
        "dodo" to R.drawable.nm_brand_dodo,
        "dropbox" to R.drawable.nm_brand_dropbox,
        "box" to R.drawable.nm_brand_box,
        "egnyte" to R.drawable.nm_brand_egnyte,
        "exa" to R.drawable.nm_brand_exa,
        "tavily" to R.drawable.nm_brand_tavily,
        "firecrawl" to R.drawable.nm_brand_firecrawl,
        "apify" to R.drawable.nm_brand_apify,
        "huggingface" to R.drawable.nm_brand_huggingface,
        "telnyx" to R.drawable.nm_brand_telnyx,
        "turkish-airlines" to R.drawable.nm_brand_turkish_airlines,
        "mercadopago" to R.drawable.nm_brand_mercadopago,
    )

    /** The drawable for [id], or null when the catalogue has no mark for it. */
    fun forId(id: String): Int? = marks[id]
}

# Shared Android storefront

The native storefront groups its primary routes around shopping. Featured,
Collections and Saved share a tab strip. Search and Account are utilities in
the store header alongside the bag. On wide screens the header fits on a
single row. Application composition still determines which destinations are
available and their order within each group.

## Shopping journey

- **Featured** leads with merchandise from the application-selected Home
  content. Product name, Storefront price and the product action sit together.
  Wide windows place the photo beside this information so the next section
  can enter view. Larger text and narrower windows stack the feature.
  A collection can lead when the feed has no featured product. Authored images
  and videos retain their relative order in Stories. Returning to Featured
  restores the shopping position.
- **Collections** opens a real product list. The collection chooser uses the
  application-selected menu and updates results in place. Filtering, sorting,
  pagination, product links and direct collection links use the existing
  catalog and typed navigation contracts.
- **Search** keeps the query above comparison rows with product photographs,
  names and prices. Recent queries and browsing provide starting points.
- **Product detail** gives the image and product identity their own space.
  A native sheet groups variant choices and the selected price. A valid
  selection enables adding to the bag. The shopper can reopen the sheet to
  change a choice. Gallery artwork keeps its original proportions.
- **Saved, Account and Bag** support distinct tasks. Saved is a shortlist,
  Account groups personal and service actions, and Bag keeps the checkout
  action with its estimated total. On short windows the checkout controls
  remain reachable by scrolling.

The shared default typefaces are Barlow and Barlow Condensed. Applications can
supply their own functional and display families. The color scheme, commerce
data and supported editorial content also remain application-owned.
[Font provenance](../../ASSET-LICENSES.md)

The top-level grouping follows Android's primary tabs pattern. Keeping names,
prices and photographs together in search results draws on observed shopping
behavior in product-list usability testing.
[Android tabs](https://developer.android.com/develop/ui/compose/components/tabs)
and [Baymard's product-list research](https://baymard.com/research-articles/product-listing-information).

## Review

The opt-in `CommerceUiRuntimeEvidenceTest` exercises the configured development
storefront on a disposable emulator. Set `captureUi=true` and use a unique
`captureRun` for each screenshot set. It uses public catalog reads, reversible
device-local saved items and private-screen fixtures.

On the API 30 emulator, Gürbakır's live feed opened on a pan and TumiArt's on
the Ustalar collection. The Gürbakır journey covered switching collections,
searching, saving products, choosing variants and returning from Stories.
Native captures also covered dark mode, 200% text, and a 1280dp-wide layout.
Populated bag and authenticated account screens used controlled data. Merchant
imagery stays in local review output. The [October v3 record](MULTIBRAND-COMMERCE-UI-V3.md)
documents the earlier design and its scoped acceptance.

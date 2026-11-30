# Shared shopping experience

## Starting point

The development baseline is `a1adbf94`, the merge of TumiArt's Gallery readability work in PR #55. It includes the previous artwork, navigation, catalog, cart and customer-account work. The owner declined the visual directions in PRs #58 and #59. Both closed PRs remain available as design history.

In the supplied 46-second Gürbakır recording, merchandise labels appeared several seconds before some photographs in the collection grid. The goblet, mug and frying pan pages devoted most of the opening screen to a single photograph. Discovering the other views required trying an arrow. The product title, price and choice of variant competed for the remaining space. The recording identified the situations to reproduce. Device frame statistics and image transfers were measured separately.

## Design decisions

* The first product view lets the shopper see the photograph, identify the product, read its price and locate the next purchase step. The photograph keeps its original proportions. A strip of selectable thumbnails shows how the views differ. Compact product pages put navigation in the margins of a portrait photo or in a top strip for a landscape photo. Back, save and cart remain reachable when the shopper scrolls into the options. The expanded viewer retains pan and zoom.
* Product options appear in the page in merchant order. A selected size or frame stays visible when the next group opens. The purchase action names the outstanding choice, then allows adding a sellable selection. An unavailable product still has a readable detail page.
* Discovery starts with an actual linked collection or product. On a collection-led Home without a featured product, a bounded live read supplies up to four items from that collection. Remote merchandising describes what to feature. Current catalog data supplies product facts.
* The account page puts the customer's identity and profile together. Orders and addresses are separate from shopping shortcuts. A guest can reach their cart and saved products before signing in. In the cart, the product row opens the item, quantity has a dedicated stepper, and removal remains a separate action. The estimated total and checkout stay reachable as the receipt scrolls. Short windows keep the same controls in the receipt.
* The shared system uses Karla for functional labels and money, with Newsreader for product names and short editorial headings. The merchant selects its palette and content. Compact Android navigation keeps persistent destination icons, with a large-text treatment and a rail on wider screens.

## Retail references

Derimod shows the current color and size with their product-level controls. Its app listing provided a reference for grouping account tasks and using recognizable persistent navigation. The Poster Club explains print dimensions in relation to frames. Le Creuset shows how a single cookware silhouette varies by color and capacity. The implementation uses the connected merchant's products, photographs, option names, pricing and availability. [Derimod product](https://derimod.com.tr/products/erkek-beyaz-bagcikli-deri-sneaker-25sfd724318) · [Derimod on Google Play](https://play.google.com/store/apps/details?id=com.akinon.derimod) · [The Poster Club size guide](https://theposterclub.com/pages/size-guide) · [Le Creuset round Dutch oven](https://www.lecreuset.com/signature-round-dutch-oven-cerise-7-2-5-qt/21177028060511.html)

## Performance

A controlled public-media read of four merchant images transferred 836,470 bytes at original size and 310,570 bytes at an uncropped 640 × 800 maximum. The photographed artwork alone fell from 399,195 to 120,070 bytes. Actual HTTP response bodies were counted. The grid and thumbnail use cases can benefit from smaller renditions while the viewer can retain higher resolution.

On the API 30 emulator, the configured TumiArt app fetched an 80,853-byte 480 × 640 rendition for the Yıldızlı Gece shelf, a 7,822-byte image for its thumbnail, and the 399,195-byte original for the large photograph. The archived Gürbakır APK reproduced the reported first-load symptom on a 30 fps recording. The first matching product tile appeared about 1,033 ms after the route changed. A repeated visit already had that tile on the first changed frame. This observation includes rendering, network and cache behavior.

The pinned navigation library used a 700 ms fade by default. Primary tabs now switch immediately. Detail navigation uses the application’s short motion duration and the system animation scale.

The Home directory composes collection photos one visible row at a time. Home restores its cart badge after the first frame and observes saved membership only when a featured product has a save control. On product pages, expanding an option group checks the current variants in one pass. Collapsed groups display the selected value without computing stock for hidden choices.

### Matched TumiArt release builds

Both builds used the same development merchant binding, package identity, local development signature and AOT compilation mode. R8 and resource shrinking were enabled. The API 30 emulator ran at 1080 × 1920, 420 dpi, in Turkish with system animation scales at 1. Each build ran in two blocks of five trials, with the order reversed in the second pair. Cold launch force-stopped the process and retained disk caches. The product route opened the same Yıldızlı Gece artwork, scrolled and returned to the collection.

Across three 30 fps recordings per build, the median time from the first visible route change to the settled artwork photograph was 467 ms on the baseline and 100 ms on the candidate. Returning to the cached collection photograph took 367 ms and 33 ms respectively. These figures describe a warm visual transition. They exclude the interval before the first screen change and the time required to fetch a new photograph.

| Android emulator measurement | Merged TumiArt | Redesigned TumiArt |
| --- | ---: | ---: |
| Cold launch to initial display, median of ten | 1,030 ms | 934.5 ms |
| Open product, scroll, go back and scroll collection, frame p50 / p95 | 27 / 67 ms | 24 / 63 ms |
| Four swipes on the product page, frame p50 / p95 | 22 / 61 ms | 22 / 57 ms |
| Frames Android classified as janky during the full journey | 87.8% | 87.1% |
| Frames Android classified as janky during isolated product swipes | 76.7% | 79.7% |

Frame times are medians of the per-run percentiles. The isolated swipes had a shorter 95th-percentile frame time and a higher share of frames missing Android’s deadline. The two-vCPU emulator used software graphics. Physical-device scrolling and first-use cellular latency remain unmeasured.

## Device checks

The configured Gürbakır application completed six Turkish instrumented journeys on API 30, including live discovery, search, option selection, saved membership and cleanup, dark mode and doubled system text. Signed-in account, profile and populated cart captures used controlled test data. TumiArt’s live read-only Home, bilingual Home matrix and gallery evidence also ran on the rendered emulator. The focused search history accessibility matrix exercised 24 combinations, including native keyboard, accessibility and touch interaction at doubled type in Turkish and English.

The registered JVM suites reported 1,110 passes and five opt-in skips. The English shared-core API 30 run reported 299 passes and ten environment-specific skips. It exercised cancellation and stock recovery in the cart, keyboard focus after resizing the photo viewer, the saved-list navigation lifecycle and scrolling a large-text collection directory.

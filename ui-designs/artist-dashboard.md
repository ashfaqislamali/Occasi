<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>Occasi Artist Dashboard</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<!-- Theme Configuration -->
<script id="tailwind-config">
      tailwind.config = {
        darkMode: "class",
        theme: {
          extend: {
            "colors": {
                "primary-container": "#962d37",
                "on-tertiary-fixed": "#281800",
                "surface-bright": "#fff8f7",
                "outline-variant": "#ddc0bf",
                "on-tertiary-fixed-variant": "#5b421a",
                "on-background": "#221919",
                "secondary": "#775656",
                "secondary-container": "#fed2d2",
                "surface-container-lowest": "#ffffff",
                "surface-container-low": "#fff0f0",
                "gold-accent": "#FFFFDDAF",
                "surface-container-high": "#f6e4e3",
                "surface-dim": "#e7d6d5",
                "on-primary-fixed": "#40000a",
                "tertiary": "#4f3810",
                "inverse-primary": "#ffb3b4",
                "error": "#ba1a1a",
                "primary": "#761522",
                "on-error": "#ffffff",
                "warm-rose": "#FFF8F7",
                "surface-variant": "#f0dede",
                "muted-border": "#857373",
                "surface-tint": "#a53841",
                "background": "#fff8f7",
                "error-container": "#ffdad6",
                "on-secondary": "#ffffff",
                "on-primary": "#ffffff",
                "tertiary-container": "#694f25",
                "on-secondary-container": "#7a5858",
                "on-surface": "#221919",
                "tertiary-fixed-dim": "#e5c18d",
                "on-tertiary": "#ffffff",
                "on-secondary-fixed-variant": "#5d3f3f",
                "inverse-on-surface": "#ffedec",
                "on-surface-variant": "#574242",
                "on-tertiary-container": "#e6c28e",
                "error-red": "#BA1A1A",
                "outline": "#8a7171",
                "primary-fixed-dim": "#ffb3b4",
                "on-primary-fixed-variant": "#85202c",
                "blush-surface": "#F4DDDD",
                "tertiary-fixed": "#ffddae",
                "surface": "#fff8f7",
                "inverse-surface": "#382e2e",
                "surface-container-highest": "#f0dede",
                "primary-fixed": "#ffdad9",
                "secondary-fixed": "#ffdad9",
                "on-error-container": "#93000a",
                "on-primary-accent": "#D06D60",
                "on-secondary-fixed": "#2c1515",
                "surface-container": "#fceae9",
                "berry-red": "#962D37",
                "on-primary-container": "#ffb4b5",
                "secondary-fixed-dim": "#e7bcbc"
            },
            "borderRadius": {
                "DEFAULT": "0.25rem",
                "lg": "0.5rem",
                "xl": "0.75rem",
                "full": "9999px"
            },
            "spacing": {
                "stack-md": "1rem",
                "gutter": "1rem",
                "stack-sm": "0.5rem",
                "margin-mobile": "1rem",
                "margin-desktop": "2.5rem",
                "stack-lg": "2rem"
            },
            "fontFamily": {
                "body-md": ["manrope"],
                "label-sm": ["manrope"],
                "title-lg": ["manrope"],
                "headline-lg-mobile": ["manrope"],
                "display-lg": ["manrope"],
                "body-sm": ["manrope"],
                "title-md": ["manrope"],
                "label-md": ["manrope"],
                "headline-lg": ["manrope"]
            },
            "fontSize": {
                "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
                "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
                "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
                "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
                "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}]
            }
          },
        },
      }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        .tab-active {
            border-bottom: 2px solid #962D37;
            color: #962D37;
        }
        body {
            background-color: #FFF8F7;
            color: #221919;
            -webkit-tap-highlight-color: transparent;
        }
        .stats-card {
            background: linear-gradient(145deg, #ffffff, #fceae9);
            box-shadow: 4px 4px 15px rgba(34, 25, 25, 0.05);
        }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
</head>
<body class="font-body-md text-body-md selection:bg-secondary-container">
<!-- Top AppBar (From Shared Components Guide) -->
<header class="fixed top-0 w-full z-50 bg-warm-rose/80 backdrop-blur-md shadow-sm flex justify-between items-center px-margin-mobile md:px-margin-desktop py-4 w-full">
<div class="flex items-center gap-3">
<div class="w-10 h-10 rounded-full bg-surface-variant overflow-hidden border border-outline-variant">
<img alt="Artist Profile" class="w-full h-full object-cover" data-alt="A professional portrait of a talented female South Asian Mehndi artist with warm lighting, wearing elegant traditional attire against a neutral studio background. The style is soft, sophisticated, and high-fidelity, reflecting a premium concierge brand identity. The color palette emphasizes warm rose and soft browns." src="https://lh3.googleusercontent.com/aida-public/AB6AXuC0lUTSSWmPI1elALlskFxgQTR94TsuksRnIoMiOlnBBsL152DMaLn9pEbU2tQHwEmClAnbrje_ZmsgzcAPRC0IUe_H9xwy_gnDtDbvh-GS2h6JQXSly0AmmQHPml0pu3JmApKfLAUXzth-_kvycYflJ81uwlar5nc48h8835Ytt49W4j2eq6WN3fQMvQELObQdkGa9OIEvUXTilEpbIS1FZylNQs988qFgg15CzF1detsGIbxi5lh1xlp0rRgTkgdoxR7IQOjme_w"/>
</div>
<h1 class="font-headline-lg-mobile text-headline-lg-mobile md:font-headline-lg md:text-headline-lg text-primary">Namaste, Aisha</h1>
</div>
<button class="w-10 h-10 flex items-center justify-center rounded-full hover:bg-surface-variant/50 transition-colors duration-200 active:scale-95 transition-transform text-on-surface-variant">
<span class="material-symbols-outlined">settings</span>
</button>
</header>
<main class="pt-24 pb-12 max-w-lg mx-auto px-margin-mobile">
<!-- Booking Stats Grid -->
<section class="grid grid-cols-3 gap-3 mb-stack-lg">
<div class="stats-card rounded-xl p-4 flex flex-col items-center justify-center text-center border border-outline-variant/30">
<span class="font-display-lg text-primary leading-none mb-1">0</span>
<span class="text-label-sm font-label-sm uppercase tracking-wider text-on-surface-variant">Today</span>
</div>
<div class="stats-card rounded-xl p-4 flex flex-col items-center justify-center text-center border border-outline-variant/30">
<span class="font-display-lg text-primary leading-none mb-1">2</span>
<span class="text-label-sm font-label-sm uppercase tracking-wider text-on-surface-variant">Upcoming</span>
</div>
<div class="stats-card rounded-xl p-4 flex flex-col items-center justify-center text-center border border-outline-variant/30">
<span class="font-display-lg text-primary leading-none mb-1">14</span>
<span class="text-label-sm font-label-sm uppercase tracking-wider text-on-surface-variant">Completed</span>
</div>
</section>
<!-- Cover Image Section -->
<section class="mb-stack-lg">
<div class="flex justify-between items-end mb-3">
<h2 class="font-title-lg text-title-lg text-on-surface">Cover Image</h2>
</div>
<div class="relative h-48 w-full rounded-xl overflow-hidden border border-outline-variant shadow-sm group">
<img alt="Cover Preview" class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-105" data-alt="A close-up, high-angle shot of a Mehndi artist's hand applying intricate henna patterns on a bride's palm. The lighting is warm and golden, highlighting the fine details of the floral and geometric motifs. The background is a soft-focus festive setting with rich textiles and traditional South Asian elements in warm rose and berry red tones." src="https://lh3.googleusercontent.com/aida-public/AB6AXuA_R510ET6GmuhsGvc4KlNxeVGVJXL0rru46E9Wc60kfA5lWRuRBRPsPiSOWjHtYr9dpM2HAE80J9c5tWm0GGp9wGk7p2BPQZwGKJJhQ7a5FgunB1AiFfMvfhjnIgtk-9k05MIi2DvBeY930hr67EX3Wef3t3tIPdANqYTTOel3WjMUcd3mK1vSwMKostS8vdRD3ZLNIY82undL9-kTb1QWgLcWux1W8TJd-WEMbFLpzAB8Fs5iISdPsNsfBRUiXppg1aUkVwo3jS8"/>
<div class="absolute inset-0 bg-gradient-to-t from-black/20 to-transparent"></div>
</div>
</section>
<!-- Portfolio Highlights -->
<section class="mb-stack-lg">
<div class="flex justify-between items-end mb-3">
<h2 class="font-title-lg text-title-lg text-on-surface">Portfolio Highlights</h2>
<span class="text-label-sm font-label-sm text-on-surface-variant">4/12 used</span>
</div>
<div class="flex gap-3 overflow-x-auto pb-2 scrollbar-hide">
<div class="flex-shrink-0 w-24 h-24 rounded-xl overflow-hidden border border-outline-variant shadow-sm">
<img alt="Portfolio 1" class="w-full h-full object-cover" data-alt="Detailed macro photograph of a bride's hands decorated with deep mahogany henna. The design features traditional paisleys and fine dots. The setting is luxurious with blurred red roses and gold jewelry in the background, maintaining a heritage modernist aesthetic with warm, elegant lighting." src="https://lh3.googleusercontent.com/aida-public/AB6AXuBJSVkrzC0zkyhWa_WX-OMu7HlkmQc_zsHYBgPjAKiIyB3TXMYVnNvQrrmD7hc8RyHVN6BH23UrKyv1AwKXHS-jbRkRQ1XrNZiH5imE3uHLmIwIRKovhHbWuMSp4gkkeJBEF3ug5DsDn1IBStdbXj58fYXA1TDbIwlg718zpi1tU32UyO0uUfC0r57cerypQfA4OIX56stlBjyb0X8a5MSG66xIAagZdKOAnowFe_yGoNuWRhCvpA42OWdfua9zm5ENWD1f16A8A7o"/>
</div>
<div class="flex-shrink-0 w-24 h-24 rounded-xl overflow-hidden border border-outline-variant shadow-sm">
<img alt="Portfolio 2" class="w-full h-full object-cover" data-alt="Close-up of intricate Mehndi patterns on a hand, showcasing the precision and artistry of the artist. The henna is dark and well-defined. Soft sunlight creates a warm atmosphere. The image feels clean and modern yet deeply rooted in tradition, consistent with the berry red and warm rose brand colors." src="https://lh3.googleusercontent.com/aida-public/AB6AXuDBTsWAunwW4VcdUtyofgNOuksv77yG-mVpWzqjkFZEZ3GBRvUXzl9Ce8Cw2QzOFqKicko2ahlJsvNP-gsLezI1UAA20koS6SIqg0hgKL8-d_1j7GZ1sEj1alg42JajXEeXemQrf_xIaKyLBRNpwVSRFI1IWf_iLl2VAy9ZQZ_GXDhkDPgwd625-jDhZ89uOeDCLUJGFhZhAgg7NCPihMBf-9qDzDbl_IvQk1B6esDc0uuVpZsWXkIkKFwUWMSvExsgpuyoZnI2v0w"/>
</div>
<div class="flex-shrink-0 w-24 h-24 rounded-xl overflow-hidden border border-outline-variant shadow-sm">
<img alt="Portfolio 3" class="w-full h-full object-cover" data-alt="Exquisite Mehndi art on the feet of a woman, featuring symmetrical floral patterns and elegant lines. The lighting is soft and flattering, emphasizing the rich texture of the henna. The background consists of soft peach silk fabric, evoking a premium and ceremonial feeling of celebration and craftsmanship." src="https://lh3.googleusercontent.com/aida-public/AB6AXuDID6kUSafBqi7wFxnliVa5Ls33b-fmNCSUIWMQmCE78P5BGVQcKWfUa-533_p4hgwQMObuY_vRgxYc0U2Ln1auhlhErzo5rMVxoZnDMRG89SQefPN0QTmBkZGNEtw6oS9uZT807nIUl5KjlHNMNILNNp1OYDDkFd1UYXeI76WeKS1WOrSzzKiCnoqtmD2fFr6vB0cP4lQWCqCpu6K9Nbv-E72NdFkBHCpYCA2HD-fixGNwclOBVa-Yj8TdyrdELnfPFJQ9F1XUph8"/>
</div>
</div>
</section>
<!-- Pricing Card -->
<section class="mb-stack-lg">
<h2 class="font-title-lg text-title-lg text-on-surface mb-3">Service Pricing</h2>
<div class="bg-white rounded-xl p-5 border border-outline-variant shadow-sm flex justify-between items-center group active:scale-[0.98] transition-all cursor-pointer">
<div>
<p class="text-label-sm font-label-sm uppercase tracking-widest text-on-surface-variant mb-1">Starting from</p>
<p class="font-display-lg text-berry-red">₹5,000</p>
</div>
</div>
</section>
<!-- Bookings List / Tabs -->
<section class="mb-stack-lg">
<nav class="flex border-b border-outline-variant/30 mb-6">
<button class="flex-1 py-3 font-title-md text-title-md tab-active transition-colors">Today's</button>
<button class="flex-1 py-3 font-title-md text-title-md text-on-surface-variant hover:text-on-surface transition-colors">Upcoming</button>
<button class="flex-1 py-3 font-title-md text-title-md text-on-surface-variant hover:text-on-surface transition-colors">Completed</button>
</nav>
<!-- Empty State -->
<div class="py-12 flex flex-col items-center justify-center text-center px-6">
<div class="w-16 h-16 rounded-full bg-surface-container flex items-center justify-center mb-4">
<span class="material-symbols-outlined text-[32px] text-muted-border">event_busy</span>
</div>
<h3 class="font-title-md text-title-md text-on-surface mb-1">No today's bookings</h3>
<p class="font-body-sm text-body-sm text-on-surface-variant">Relax! You have a clear schedule for the day. Use this time to update your portfolio.</p>
<button class="mt-8 bg-berry-red text-white px-8 py-3 rounded-full font-label-md text-label-md shadow-lg shadow-berry-red/20 active:scale-95 transition-all">
                    View Calendar
                </button>
</div>
</section>
</main>
<script>
        // Simple Tab Switcher Logic
        const tabs = document.querySelectorAll('nav button');
        tabs.forEach(tab => {
            tab.addEventListener('click', () => {
                tabs.forEach(t => t.classList.remove('tab-active', 'text-on-surface'));
                tabs.forEach(t => t.classList.add('text-on-surface-variant'));
                tab.classList.add('tab-active', 'text-on-surface');
                tab.classList.remove('text-on-surface-variant');
            });
        });
    </script>
</body></html>
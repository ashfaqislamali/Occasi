<!DOCTYPE html><html class="light" lang="en"><head>
<meta charset="utf-8">
<meta content="width=device-width, initial-scale=1.0" name="viewport">
<title>Occasi - All Designs</title>
<!-- Material Symbols -->
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet">
<!-- Google Fonts: Manrope -->
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet">
<!-- Tailwind CSS -->
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "surface-container-low": "#fff0f0",
                        "surface": "#fff8f7",
                        "on-surface": "#221919",
                        "primary-container": "#962d37",
                        "on-tertiary-fixed": "#281800",
                        "tertiary-fixed-dim": "#e5c18d",
                        "gold-accent": "#FFFFDDAF",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "berry-red": "#962D37",
                        "surface-container-high": "#f6e4e3",
                        "on-primary-fixed-variant": "#85202c",
                        "surface-bright": "#fff8f7",
                        "on-secondary-container": "#7a5858",
                        "on-primary": "#ffffff",
                        "on-secondary-fixed-variant": "#5d3f3f",
                        "surface-container-highest": "#f0dede",
                        "secondary-container": "#fed2d2",
                        "background": "#fff8f7",
                        "on-secondary-fixed": "#2c1515",
                        "error": "#ba1a1a",
                        "surface-tint": "#a53841",
                        "primary": "#761522",
                        "blush-surface": "#F4DDDD",
                        "error-container": "#ffdad6",
                        "on-error": "#ffffff",
                        "primary-fixed": "#ffdad9",
                        "on-primary-accent": "#D06D60",
                        "on-background": "#221919",
                        "outline": "#8a7171",
                        "surface-container-lowest": "#ffffff",
                        "surface-container": "#fceae9",
                        "error-red": "#BA1A1A",
                        "primary-fixed-dim": "#ffb3b4",
                        "inverse-on-surface": "#ffedec",
                        "on-surface-variant": "#574242",
                        "outline-variant": "#ddc0bf",
                        "on-error-container": "#93000a",
                        "secondary-fixed-dim": "#e7bcbc",
                        "muted-border": "#857373",
                        "warm-rose": "#FFF8F7",
                        "tertiary-fixed": "#ffddae",
                        "surface-dim": "#e7d6d5",
                        "on-primary-fixed": "#40000a",
                        "surface-variant": "#f0dede",
                        "on-primary-container": "#ffb4b5",
                        "inverse-primary": "#ffb3b4",
                        "tertiary-container": "#694f25",
                        "on-tertiary-container": "#e6c28e",
                        "inverse-surface": "#382e2e",
                        "tertiary": "#4f3810",
                        "secondary-fixed": "#ffdad9",
                        "on-secondary": "#ffffff",
                        "on-tertiary": "#ffffff",
                        "secondary": "#775656"
                    },
                    "borderRadius": {
                        "DEFAULT": "0.25rem",
                        "lg": "0.5rem",
                        "xl": "0.75rem",
                        "full": "9999px"
                    },
                    "spacing": {
                        "margin-mobile": "1rem",
                        "gutter": "1rem",
                        "stack-sm": "0.5rem",
                        "stack-md": "1rem",
                        "stack-lg": "2rem",
                        "margin-desktop": "2.5rem"
                    },
                    "fontFamily": {
                        "display-lg": ["manrope"],
                        "title-lg": ["manrope"],
                        "headline-lg-mobile": ["manrope"],
                        "body-md": ["manrope"],
                        "label-sm": ["manrope"],
                        "headline-lg": ["manrope"],
                        "title-md": ["manrope"],
                        "body-sm": ["manrope"],
                        "label-md": ["manrope"]
                    },
                    "fontSize": {
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                        "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
                        "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                        "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
                        "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}]
                    }
                },
            },
        }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        .hide-scrollbar::-webkit-scrollbar {
            display: none;
        }
        .hide-scrollbar {
            -ms-overflow-style: none;
            scrollbar-width: none;
        }
        .glass-pill {
            backdrop-filter: blur(12px);
            background: rgba(255, 248, 247, 0.85);
        }
        .nav-pill-active {
            background-color: rgba(150, 45, 55, 0.1);
        }
        .tab-active-indicator {
            position: absolute;
            bottom: 0;
            left: 0;
            width: 100%;
            height: 3px;
            background-color: #962D37;
            border-radius: 999px 999px 0 0;
        }
        /* Horizontal scrolling grid setup */
        .two-row-grid {
            display: grid;
            grid-template-rows: repeat(2, auto);
            grid-auto-flow: column;
            gap: 1rem;
        }
        .design-card {
            width: 200px; /* "A little bit big" size matching SCREEN_143 aspect */
        }
    </style>
</head>
<body class="bg-background text-on-surface font-body-md selection:bg-secondary-container min-h-screen">
<!-- Top App Bar -->
<header class="fixed top-0 left-0 w-full z-40 bg-background h-16 flex items-center px-margin-mobile">
<div class="flex items-center gap-4 w-full">
<button class="w-10 h-10 flex items-center justify-center rounded-full hover:bg-surface-container transition-colors active:scale-95">
<span class="material-symbols-outlined text-berry-red" data-icon="arrow_back">arrow_back</span>
</button>
<h1 class="text-headline-lg-mobile font-headline-lg-mobile text-berry-red">All Designs</h1>
</div>
</header>
<main class="pt-16 pb-32">
<!-- Search Section -->
<section class="px-margin-mobile mt-4">
<div class="relative group">
<span class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-outline group-focus-within:text-berry-red transition-colors" data-icon="search">search</span>
<input class="w-full h-14 pl-12 pr-4 bg-surface-container-low border-2 border-transparent focus:border-berry-red focus:bg-background rounded-xl transition-all duration-300 font-body-md outline-none placeholder:text-outline-variant" placeholder="Search designs..." type="text">
</div>
</section>
<!-- Main Categories Tabs -->
<nav class="mt-6 border-b border-outline-variant/30">
<div class="flex px-margin-mobile gap-6 overflow-x-auto hide-scrollbar">
<button class="tab-btn flex-shrink-0 pb-3 text-title-md font-title-md text-berry-red relative" id="tab-all">
                    All
                    <div class="tab-active-indicator"></div>
</button>
<button class="tab-btn flex-shrink-0 pb-3 text-title-md font-title-md text-outline hover:text-on-surface transition-colors relative" id="tab-hand">
                    Hand
                </button>
<button class="tab-btn flex-shrink-0 pb-3 text-title-md font-title-md text-outline hover:text-on-surface transition-colors relative" id="tab-feet">
                    Feet
                </button>
<button class="tab-btn flex-shrink-0 pb-3 text-title-md font-title-md text-outline hover:text-on-surface transition-colors relative" id="tab-bridal">
                    Bridal
                </button>
</div>
</nav>
<!-- Occasional Chips -->
<div class="mt-4 flex overflow-x-auto hide-scrollbar px-margin-mobile gap-3">
<button class="px-5 py-2 rounded-full bg-berry-red text-white text-label-md font-label-md whitespace-nowrap">All Occasions</button>
<button class="px-5 py-2 rounded-full bg-surface-container-high text-on-surface-variant text-label-md font-label-md whitespace-nowrap hover:bg-surface-container-highest">Arabic</button>
<button class="px-5 py-2 rounded-full bg-surface-container-high text-on-surface-variant text-label-md font-label-md whitespace-nowrap hover:bg-surface-container-highest">Elegant</button>
<button class="px-5 py-2 rounded-full bg-surface-container-high text-on-surface-variant text-label-md font-label-md whitespace-nowrap hover:bg-surface-container-highest">Festive</button>
<button class="px-5 py-2 rounded-full bg-surface-container-high text-on-surface-variant text-label-md font-label-md whitespace-nowrap hover:bg-surface-container-highest">Floral</button>
</div>
<!-- Scrollable Sections -->
<div class="mt-6 space-y-8">
<!-- Simple Designs Section -->
<section>
<div class="flex justify-between items-center px-margin-mobile mb-4">
<h2 class="text-title-lg font-title-lg text-on-surface">Simple Designs</h2>

</div>
<div class="overflow-x-auto hide-scrollbar px-margin-mobile">
<div class="two-row-grid">
<!-- Simple: Mandala Bloom -->
<article class="design-card flex flex-col bg-blush-surface rounded-2xl overflow-hidden shadow-sm">
<div class="relative aspect-square overflow-hidden">
<img alt="Mandala Bloom" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida/AP1WRLu2fT2lQB191b5E5XnAz5RLQL-JYnH6G_hddBB9q5-0Z1DxPALhz1pfXIqCYhTnTMXPiPmMpO3330elrv5HN199zYEKpAYjbv8Zsk8syjhOKY-Cov2DjE9oJ-fySaU_98GsHFqeQK33YUjexm-hNEwAsmd-mO5C6eES88fvhu0LQLYoIFdcWKEg1e092KL5PHFXfmVyIM7_iYx1EzWYR8G0kfYPs3R1hO0Hctl1j3kI5flwmVhuNAr1yNU">
<div class="absolute top-3 right-3">
<button class="w-8 h-8 flex items-center justify-center rounded-full bg-white/90 backdrop-blur-sm text-berry-red"><span class="material-symbols-outlined text-[20px]" data-icon="favorite_border">favorite_border</span></button>
</div>
<div class="absolute bottom-3 left-3"><span class="bg-berry-red text-white text-[10px] font-bold px-2 py-0.5 rounded uppercase">Simple</span></div>
</div>
<div class="p-3">
<h3 class="text-title-md font-title-md text-on-surface truncate">Mandala Bloom</h3>
<div class="flex justify-between items-center mt-1">
<span class="text-label-md font-label-md text-on-surface-variant">From <span class="text-berry-red font-bold">₹100</span></span>
</div>
</div>
</article>
<!-- Simple: Modern Minimalist -->
<article class="design-card flex flex-col bg-blush-surface rounded-2xl overflow-hidden shadow-sm">
<div class="relative aspect-square overflow-hidden">
<img alt="Modern Minimalist" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida/AP1WRLvvWoZyvLLPUCtVEHUX05iyIHCOyTl_AQ01dus_UHeOKi7N3IJNJQnV6h8tZ7T_8ffubF8Ciqxovj0yiusjxIv-W7se3keh4GoeTLkfnjs58Xk7IS9aNGqlyd4Zy_Q383yQjw_XpJlEFiaCDsvh2QHdLZkwYXmquKj3SM9cA6AQyitydvATsCypqe5L_9Cj4fXl1sVCeSeKLNL8khE--_wPbYBOSkpxwYMZehVSHK11zNsVjIrjy041Fg">
<div class="absolute top-3 right-3">
<button class="w-8 h-8 flex items-center justify-center rounded-full bg-white/90 backdrop-blur-sm text-berry-red"><span class="material-symbols-outlined text-[20px]" data-icon="favorite_border">favorite_border</span></button>
</div>
<div class="absolute bottom-3 left-3"><span class="bg-berry-red text-white text-[10px] font-bold px-2 py-0.5 rounded uppercase">Simple</span></div>
</div>
<div class="p-3">
<h3 class="text-title-md font-title-md text-on-surface truncate">Modern Minimalist</h3>
<div class="flex justify-between items-center mt-1">
<span class="text-label-md font-label-md text-on-surface-variant">From <span class="text-berry-red font-bold">₹200</span></span>
</div>
</div>
</article>
<!-- Simple: Geometric Minimalist -->
<article class="design-card flex flex-col bg-blush-surface rounded-2xl overflow-hidden shadow-sm">
<div class="relative aspect-square overflow-hidden">
<img alt="Geometric Minimalist" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida/AP1WRLtjOILV5kOLtVETC5c0kVRepAMtgqZrH798_xv66r1qbYPCgNuRBepvWH-6TrlkYprzgeFAa_oaPcE8j_gZLh0WkFtfGKq5ifCR_2NufJ-56h7F9Fw_yEUHwIhjw9H712bbG1xYgrMiP5DPYxe_r0H3pZagH6vibNq0kzYjvcu0JAyd9sn39H14T5AxIHqmr2EuBt2faPnXHHtKM-Zp8iZCxiB1ZnLdO_s44Llyt4DLlopMg-8FLYigDg">
<div class="absolute top-3 right-3">
<button class="w-8 h-8 flex items-center justify-center rounded-full bg-white/90 backdrop-blur-sm text-berry-red"><span class="material-symbols-outlined text-[20px]" data-icon="favorite_border">favorite_border</span></button>
</div>
<div class="absolute bottom-3 left-3"><span class="bg-berry-red text-white text-[10px] font-bold px-2 py-0.5 rounded uppercase">Simple</span></div>
</div>
<div class="p-3">
<h3 class="text-title-md font-title-md text-on-surface truncate">Geometric Minimalist</h3>
<div class="flex justify-between items-center mt-1">
<span class="text-label-md font-label-md text-on-surface-variant">From <span class="text-berry-red font-bold">₹250</span></span>
</div>
</div>
</article>
</div>
</div>
</section>
<!-- Mid Designs Section -->
<section>
<div class="flex justify-between items-center px-margin-mobile mb-4">
<h2 class="text-title-lg font-title-lg text-on-surface">Mid Designs</h2>

</div>
<div class="overflow-x-auto hide-scrollbar px-margin-mobile">
<div class="two-row-grid">
<!-- Mid: Mandala Sole -->
<article class="design-card flex flex-col bg-blush-surface rounded-2xl overflow-hidden shadow-sm">
<div class="relative aspect-square overflow-hidden">
<img alt="Mandala Sole" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida/AP1WRLt69_oJQX8DnWTXZVDSMXm6AXH9GwAu6zzxAvrh-un9aAzyQMtfbnN_DE6lNkPY0VpHj1S-fWUu0clvGssDB-lphrFWpZ3PODP4lGvyHi9mhEUd2dYofEdrKzqHIWqXMdikYCErI1TMtK1T_l0s6JAQXM4v03w9ZbyDMQGLuHppNYAw6m7DgoJ3Fk3DgQLHTf0NgPkO8VYw6OYjEnSP8k5e1ZJ28YxfrGFS_P9yBDEvdukB5Dz89wlQ1Q">
<div class="absolute top-3 right-3">
<button class="w-8 h-8 flex items-center justify-center rounded-full bg-white/90 backdrop-blur-sm text-berry-red"><span class="material-symbols-outlined text-[20px]" data-icon="favorite_border">favorite_border</span></button>
</div>
<div class="absolute bottom-3 left-3"><span class="bg-berry-red text-white text-[10px] font-bold px-2 py-0.5 rounded uppercase">Mid</span></div>
</div>
<div class="p-3">
<h3 class="text-title-md font-title-md text-on-surface truncate">Mandala Sole</h3>
<div class="flex justify-between items-center mt-1">
<span class="text-label-md font-label-md text-on-surface-variant">From <span class="text-berry-red font-bold">₹150</span></span>
</div>
</div>
</article>
<!-- Mid: Floral Vine -->
<article class="design-card flex flex-col bg-blush-surface rounded-2xl overflow-hidden shadow-sm">
<div class="relative aspect-square overflow-hidden">
<img alt="Floral Vine" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida/AP1WRLvTzad-A97WEGhvSC4qAfTajUzlqF5rH3lO6UPHTHMSW9b57UfYSs7lC1lUqq8IBJfoRNO-Wuq06QZVH4Kjg3FNaBJn665wNfSZ8aYDGvUEPx5IPJThn-blTQIJXpFhrtSvALmEk9NKWUlm9UmMzGojEldKAwwoZbtKCnig8n9QGNLJkWe_KShzFb1ZQgT2c9NyZ55N9gdbMtglrRcpAhkpChkQF6UOSBaDFjHLBGEfPR67uQ_vLwt0eJk">
<div class="absolute top-3 right-3">
<button class="w-8 h-8 flex items-center justify-center rounded-full bg-white/90 backdrop-blur-sm text-berry-red"><span class="material-symbols-outlined text-[20px]" data-icon="favorite_border">favorite_border</span></button>
</div>
<div class="absolute bottom-3 left-3"><span class="bg-berry-red text-white text-[10px] font-bold px-2 py-0.5 rounded uppercase">Mid</span></div>
</div>
<div class="p-3">
<h3 class="text-title-md font-title-md text-on-surface truncate">Floral Vine</h3>
<div class="flex justify-between items-center mt-1">
<span class="text-label-md font-label-md text-on-surface-variant">From <span class="text-berry-red font-bold">₹300</span></span>
</div>
</div>
</article>
<!-- Mid: Floral Anklet -->
<article class="design-card flex flex-col bg-blush-surface rounded-2xl overflow-hidden shadow-sm">
<div class="relative aspect-square overflow-hidden">
<img alt="Floral Anklet" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida/AP1WRLtvY9GUFfusJqA2VKoDgbv93IvqxQ7jr3fun5ObezENFw_NqgRySpDTS94M5G2MewWlG7eaPN5DvSayS_5iSa7B2J7FJ1zdYSIRKjN9BU5MtMPq83tV1I4YeI6p8rlomh8YreKhVdoKQK_j7c4LutPN_gq74NWLvA0xiNSUEn01MJCemhSef-1nYrUX1YUlXXX7y4_3HXTsc1EhonI2dxBJxIQp--2wVZm2ECrhvRMbBG0WF8cc0rGiGmk">
<div class="absolute top-3 right-3">
<button class="w-8 h-8 flex items-center justify-center rounded-full bg-white/90 backdrop-blur-sm text-berry-red"><span class="material-symbols-outlined text-[20px]" data-icon="favorite_border">favorite_border</span></button>
</div>
<div class="absolute bottom-3 left-3"><span class="bg-berry-red text-white text-[10px] font-bold px-2 py-0.5 rounded uppercase">Mid</span></div>
</div>
<div class="p-3">
<h3 class="text-title-md font-title-md text-on-surface truncate">Floral Anklet</h3>
<div class="flex justify-between items-center mt-1">
<span class="text-label-md font-label-md text-on-surface-variant">From <span class="text-berry-red font-bold">₹450</span></span>
</div>
</div>
</article>
</div>
</div>
</section>
<!-- Complex Designs Section -->
<section>
<div class="flex justify-between items-center px-margin-mobile mb-4">
<h2 class="text-title-lg font-title-lg text-on-surface">Complex Designs</h2>

</div>
<div class="overflow-x-auto hide-scrollbar px-margin-mobile">
<div class="two-row-grid">
<!-- Complex: Traditional Jali -->
<article class="design-card flex flex-col bg-blush-surface rounded-2xl overflow-hidden shadow-sm">
<div class="relative aspect-square overflow-hidden">
<img alt="Traditional Jali" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida/AP1WRLvT7k0XSu1rNJhXHbyT9LzdYvBTaXeft0gb_rPPhhBZ0Sx_XhVsfx53BBDfJZ7CWuRSiGVp_DeWnJ69nm-XYlo4Q8i-Cksy1J0K7E9-wlzHYh7Dl0YCDLxuc3kjMCrSMP6Bohg6JRlh4Rfh5yochrlunPRTz7mFli94YLorlW8UwwkXtl4hPZpJ8SdKMZ1I5Hv9g3_Tgc4T9LK9MZBeQQo8qHyhG9dNCttpI9r459bc4_q63CrYWrvOrJ8">
<div class="absolute top-3 right-3">
<button class="w-8 h-8 flex items-center justify-center rounded-full bg-white/90 backdrop-blur-sm text-berry-red"><span class="material-symbols-outlined text-[20px]" data-icon="favorite_border">favorite_border</span></button>
</div>
<div class="absolute bottom-3 left-3"><span class="bg-berry-red text-white text-[10px] font-bold px-2 py-0.5 rounded uppercase">Complex</span></div>
</div>
<div class="p-3">
<h3 class="text-title-md font-title-md text-on-surface truncate">Traditional Jali</h3>
<div class="flex justify-between items-center mt-1">
<span class="text-label-md font-label-md text-on-surface-variant">From <span class="text-berry-red font-bold">₹500</span></span>
</div>
</div>
</article>
<!-- Complex: Royal Bridal -->
<article class="design-card flex flex-col bg-blush-surface rounded-2xl overflow-hidden shadow-sm">
<div class="relative aspect-square overflow-hidden">
<img alt="Royal Bridal" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida/AP1WRLuIyHkAFFY_R2oaRgQl2ZKvxDTDDRLKp89ZtW58M2TrfSYmDOFeSar4vWuAYiOhOvJu53njsCJVY1b6QTQetbraWvt5u6Jn25ZrkaLLZ5rQ_lJbgXrMTPaGM5n9sWFmHJ-43fqOvK6oL_7D-WHd-pZqmUdDaKZcPg2qPDAWDs8Un88Ag9bz7DJBz6y-jC20d9jkEywiHc3xdC5zAVzN90r-S12djRuiA2RgHul8piu6Ff_7VUEBht60Tw">
<div class="absolute top-3 right-3">
<button class="w-8 h-8 flex items-center justify-center rounded-full bg-white/90 backdrop-blur-sm text-berry-red"><span class="material-symbols-outlined text-[20px]" data-icon="favorite_border">favorite_border</span></button>
</div>
<div class="absolute bottom-3 left-3"><span class="bg-berry-red text-white text-[10px] font-bold px-2 py-0.5 rounded uppercase">Bridal</span></div>
</div>
<div class="p-3">
<h3 class="text-title-md font-title-md text-on-surface truncate">Royal Bridal</h3>
<div class="flex justify-between items-center mt-1">
<span class="text-label-md font-label-md text-on-surface-variant">From <span class="text-berry-red font-bold">₹800</span></span>
</div>
</div>
</article>
<!-- Complex: Lotus Lattice -->
<article class="design-card flex flex-col bg-blush-surface rounded-2xl overflow-hidden shadow-sm">
<div class="relative aspect-square overflow-hidden">
<img alt="Lotus Lattice" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida/AP1WRLujVzlnZ-fBcRa4PNrthg3HQeC0OXT5fz0FaGtjxUHQ9KdAqSTqjDgZ-wniBQtNypPhiwHh0kocKqXmRyZTgyPVEjUH6wt6G28gQD8yWcZW_qi7ZKm7g19uaX8S7hjIzJZ_Q6_YH_EVhxmBQ5tKbY0uexo3RPezKyi74WFaz6pUZIFHfZQ3ysVIeHjRQUmzFHejT78OQgwZj-AHkc4AM9rK5lovHbRDISW4E1x9yk5cwi_lyAupgRCKRA">
<div class="absolute top-3 right-3">
<button class="w-8 h-8 flex items-center justify-center rounded-full bg-white/90 backdrop-blur-sm text-berry-red"><span class="material-symbols-outlined text-[20px]" data-icon="favorite_border">favorite_border</span></button>
</div>
<div class="absolute bottom-3 left-3"><span class="bg-berry-red text-white text-[10px] font-bold px-2 py-0.5 rounded uppercase">Complex</span></div>
</div>
<div class="p-3">
<h3 class="text-title-md font-title-md text-on-surface truncate">Lotus Lattice</h3>
<div class="flex justify-between items-center mt-1">
<span class="text-label-md font-label-md text-on-surface-variant">From <span class="text-berry-red font-bold">₹500</span></span>
</div>
</div>
</article>
</div>
</div>
</section>
</div>
</main>
<!-- Bottom Navigation: Concept 7 Floating Monogram Pill -->
<nav class="fixed bottom-6 left-1/2 -translate-x-1/2 w-[90%] max-w-md h-16 glass-pill rounded-full border border-outline-variant/20 shadow-lg flex items-center justify-between px-2 z-50">
<!-- Explore (Active) -->
<button class="flex flex-col items-center justify-center flex-1 h-12 rounded-full nav-pill-active text-berry-red group active:scale-95 transition-transform duration-200">
<span class="material-symbols-outlined" data-icon="explore">explore</span>
<span class="text-label-sm font-label-sm font-bold">Explore</span>
</button>
<!-- Bookings -->
<button class="flex flex-col items-center justify-center flex-1 h-12 rounded-full text-on-surface-variant hover:text-berry-red group active:scale-95 transition-transform duration-200">
<span class="material-symbols-outlined" data-icon="calendar_month">calendar_month</span>
<span class="text-label-sm font-label-sm">Bookings</span>
</button>
<!-- Center Monogram -->
<div class="relative w-14 h-14 -mt-2 bg-berry-red rounded-full flex items-center justify-center shadow-md active:scale-90 transition-transform duration-300 ring-4 ring-background">
<img alt="Occasi Monogram" class="w-8 h-8 object-contain" src="https://lh3.googleusercontent.com/aida-public/AB6AXuBeEg5oCoMS6SbYwU5JTL6m56oDJ4WQxWdsihgRKIIsmcQKsSgdmJH8NiK5fAk6Hidt77l4IVxQqOz295MCLSeBcdp2HQ77XDZ4xbK5WCBt8t5QWx1H0vhKY4aU_MZRfRyFOL83PM-K6IuFuv0Jicyu57KpCiLpttchiXHHRHRQWJUCBkqQAMjlGs1ea8I6SpTuKsq2LWu-Qw2aPo_WjuWZiMlbpqJ4CKkz8iHv7QM1n2PhmT2ZjKxKVFin-jXzpDFY-fUxy3TZriA">
</div>
<!-- Favorites -->
<button class="flex flex-col items-center justify-center flex-1 h-12 rounded-full text-on-surface-variant hover:text-berry-red group active:scale-95 transition-transform duration-200">
<span class="material-symbols-outlined" data-icon="favorite_border">favorite_border</span>
<span class="text-label-sm font-label-sm">Favorites</span>
</button>
<!-- Profile -->
<button class="flex flex-col items-center justify-center flex-1 h-12 rounded-full text-on-surface-variant hover:text-berry-red group active:scale-95 transition-transform duration-200">
<span class="material-symbols-outlined" data-icon="person_outline">person_outline</span>
<span class="text-label-sm font-label-sm">Profile</span>
</button>
</nav>
<script>
        // Simple scroll behavior for header
        let lastScroll = 0;
        window.addEventListener('scroll', () => {
            const currentScroll = window.pageYOffset;
            const header = document.querySelector('header');
            if (currentScroll > lastScroll && currentScroll > 100) {
                header.style.transform = 'translateY(-100%)';
            } else {
                header.style.transform = 'translateY(0)';
            }
            header.style.transition = 'transform 0.3s ease-in-out';
            lastScroll = currentScroll;
        });
    </script>


</body></html>
<!DOCTYPE html><html class="light" lang="en" style=""><head>
<meta charset="utf-8">
<meta content="width=device-width, initial-scale=1.0" name="viewport">
<title>All Artists - Occasi</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet">
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet">
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet">
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "on-primary-accent": "#D06D60",
                        "on-secondary": "#ffffff",
                        "surface-container-lowest": "#ffffff",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "surface-bright": "#fff8f7",
                        "primary-container": "#962d37",
                        "error-container": "#ffdad6",
                        "on-error-container": "#93000a",
                        "on-tertiary": "#ffffff",
                        "inverse-on-surface": "#ffedec",
                        "gold-accent": "#FFFFDDAF",
                        "blush-surface": "#F4DDDD",
                        "on-secondary-fixed-variant": "#5d3f3f",
                        "on-tertiary-fixed": "#281800",
                        "on-secondary-container": "#7a5858",
                        "berry-red": "#962D37",
                        "on-tertiary-container": "#e6c28e",
                        "on-primary": "#ffffff",
                        "error-red": "#BA1A1A",
                        "on-primary-fixed": "#40000a",
                        "secondary-fixed-dim": "#e7bcbc",
                        "on-primary-fixed-variant": "#85202c",
                        "tertiary-container": "#694f25",
                        "primary-fixed": "#ffdad9",
                        "primary": "#761522",
                        "inverse-surface": "#382e2e",
                        "warm-rose": "#FFF8F7",
                        "surface-container-low": "#fff0f0",
                        "secondary-fixed": "#ffdad9",
                        "surface-variant": "#f0dede",
                        "inverse-primary": "#ffb3b4",
                        "surface": "#fff8f7",
                        "surface-dim": "#e7d6d5",
                        "surface-tint": "#a53841",
                        "surface-container-highest": "#f0dede",
                        "secondary": "#775656",
                        "outline-variant": "#ddc0bf",
                        "secondary-container": "#fed2d2",
                        "on-background": "#221919",
                        "tertiary": "#4f3810",
                        "on-secondary-fixed": "#2c1515",
                        "on-primary-container": "#ffb4b5",
                        "on-error": "#ffffff",
                        "on-surface-variant": "#574242",
                        "surface-container": "#fceae9",
                        "surface-container-high": "#f6e4e3",
                        "tertiary-fixed": "#ffddae",
                        "error": "#ba1a1a",
                        "tertiary-fixed-dim": "#e5c18d",
                        "on-surface": "#221919",
                        "outline": "#8a7171",
                        "primary-fixed-dim": "#ffb3b4",
                        "muted-border": "#857373",
                        "background": "#fff8f7"
                    },
                    "borderRadius": {
                        "DEFAULT": "0.25rem",
                        "lg": "0.5rem",
                        "xl": "0.75rem",
                        "full": "9999px"
                    },
                    "spacing": {
                        "stack-sm": "0.5rem",
                        "stack-md": "1rem",
                        "stack-lg": "2rem",
                        "margin-desktop": "2.5rem",
                        "gutter": "1rem",
                        "margin-mobile": "1rem"
                    },
                    "fontFamily": {
                        "display-lg": ["manrope"],
                        "title-md": ["manrope"],
                        "label-md": ["manrope"],
                        "label-sm": ["manrope"],
                        "title-lg": ["manrope"],
                        "body-md": ["manrope"],
                        "headline-lg-mobile": ["manrope"],
                        "headline-lg": ["manrope"],
                        "body-sm": ["manrope"]
                    },
                    "fontSize": {
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                        "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
                        "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
                        "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}]
                    }
                },
            },
        }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        .nav-cutout {
            mask: radial-gradient(circle 38px at 50% 0, transparent 40px, black 41px);
            -webkit-mask: radial-gradient(circle 38px at 50% 0, transparent 40px, black 41px);
        }
        .artist-card-shadow {
            box-shadow: 0 4px 12px rgba(34, 25, 25, 0.05);
        }
    </style>
</head>
<body class="bg-background text-on-surface font-body-md text-body-md min-h-screen">
<!-- Top App Bar -->
<header class="fixed top-0 w-full z-50 bg-surface/80 backdrop-blur-md">
<div class="flex items-center px-margin-mobile h-16 max-w-screen-xl mx-auto">
<button aria-label="Go back" class="p-2 -ml-2 text-berry-red active:scale-95 transition-transform">
<span class="material-symbols-outlined text-[28px]">arrow_back</span>
</button>
<div class="ml-2 flex flex-col justify-center">
<h1 class="font-headline-lg-mobile text-headline-lg-mobile text-berry-red tracking-tight leading-tight">Henna Artists</h1>
<p class="font-label-sm text-label-sm text-secondary -mt-0.5">Top-rated in Mumbai</p>
</div>
<div class="ml-auto flex items-center gap-3">
<button class="p-2 text-on-surface-variant hover:bg-surface-variant rounded-full transition-colors" aria-label="Advanced sorting and filtering options">
<span class="material-symbols-outlined">filter_list</span>
</button>
</div>
</div>
</header>
<!-- Main Content Area -->
<main class="pt-20 pb-28 px-margin-mobile max-w-screen-xl mx-auto">
<!-- Filter/Quick Stats Bar -->
<div class="flex items-center justify-between mb-stack-md py-2 overflow-x-auto no-scrollbar gap-stack-sm">
<div class="flex gap-2"><span class="px-4 py-1.5 rounded-full bg-secondary-container text-on-secondary-fixed-variant font-label-md text-label-md whitespace-nowrap">Under ₹2000</span><span class="px-4 py-1.5 rounded-full border border-outline-variant text-on-surface-variant font-label-md text-label-md whitespace-nowrap">Under ₹3000</span><span class="px-4 py-1.5 rounded-full border border-outline-variant text-on-surface-variant font-label-md text-label-md whitespace-nowrap">₹5000+</span></div>

</div>
<!-- Artists Grid -->
<section class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
<!-- Artist Card 1 -->
<div class="bg-surface-container rounded-xl overflow-hidden artist-card-shadow group transition-all duration-300 hover:-translate-y-1 cursor-pointer">
<div class="relative aspect-[4/3] overflow-hidden">
<img alt="Intricate Mehndi design on palms" class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-110" data-alt="Close-up of a detailed and professional henna application on a person's palms, showcasing intricate floral and geometric patterns in a deep berry-red hue. The lighting is soft and warm, emphasizing the texture of the dried henna paste against clear skin. The overall aesthetic is elegant and heritage-focused, reflecting a high-end salon or traditional celebration environment with a clean, light-mode background." src="https://lh3.googleusercontent.com/aida-public/AB6AXuDRY0-DiUyiH9Ck22ZD-EYINL7ex5t8uCOC2DddD5uuJwcXNEDofkF3GSV7g0MoXi53cQgxvI_bv3cSRzKQokbtk8J2b9CzUTQQlnXD-LBKuwUFuRsx5XnIt9iydq10chGFjNl9IluCA4HFIOhzOylJPlcvy9DFzXNOlq2r9LFqQ1jyrJwllCzi2bxWrBgcPEar1ApQx9PMbhFu9DaiaUjto6hAVuUd2T-Ol2Kzgs97m8kV3lvROAXrvfbkRKbzyt4H6iOQdqx-MuA">
<div class="absolute top-3 right-3 flex flex-col gap-2">
<button class="p-2 bg-white/90 backdrop-blur-sm rounded-full shadow-md text-berry-red active:scale-90 transition-transform">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">favorite</span>
</button>
</div>
<div class="absolute bottom-3 left-3">
<div class="flex items-center gap-1 px-2 py-1 bg-tertiary-fixed text-on-tertiary-fixed rounded-lg text-label-sm font-label-md shadow-sm">
<span class="material-symbols-outlined text-[14px]" style="font-variation-settings: 'FILL' 1;">star</span>
<span class="">4.9</span>
</div>
</div>
</div>
<div class="p-4">
<div class="flex justify-between items-start mb-1">
<h3 class="font-title-lg text-title-lg text-on-surface">Zoya Mehndi</h3>
<p class="text-berry-red font-title-md text-title-md">From ₹1,200</p>
</div>
<div class="flex items-center gap-1 text-on-surface-variant font-body-sm text-body-sm">
<span class="material-symbols-outlined text-[16px]">location_on</span>
<span class="">Bandra West, Mumbai</span>
</div>

</div>
</div>
<!-- Artist Card 2 -->
<div class="bg-surface-container rounded-xl overflow-hidden artist-card-shadow group transition-all duration-300 hover:-translate-y-1 cursor-pointer">
<div class="relative aspect-[4/3] overflow-hidden">
<img alt="Henna artist at work" class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-110" data-alt="A professional artist skillfully applying delicate henna patterns to a client's hand using a cone. The scene is bright and airy with soft focus in the background, suggesting a luxurious boutique setting. The color palette is dominated by warm rose tones and soft whites, with the rich brown of the henna as the primary focus. The image conveys artisanal precision and a premium service experience." src="https://lh3.googleusercontent.com/aida-public/AB6AXuDMrXAove8-tzlxpF03-A6dQHPPLoYLufXTWBkwCZAeKDMk_PVUPruMvEjOor4K3VeyYGqDTvl4tXIyzGmFcvbPW2RT-pPSRkubxh94RYzRr2hYqqR4CxPeVbSbPlRoIvzmPDvdxi7L1QQnC3bsUJETMJ9jbGE4zK2WtV4tgFB_uketfw9fmDmYXSFosX2552oJbd32_VYJNUV3bdOjDbORCZbI1afQAJdyMXQmDvtRlukCY3363T7P4esmz_x62Pl58U9t1oxB-wE">
<div class="absolute top-3 right-3 flex flex-col gap-2">
<button class="p-2 bg-white/90 backdrop-blur-sm rounded-full shadow-md text-on-surface-variant active:scale-90 transition-transform">
<span class="material-symbols-outlined">favorite</span>
</button>
</div>
<div class="absolute bottom-3 left-3">
<div class="flex items-center gap-1 px-2 py-1 bg-tertiary-fixed text-on-tertiary-fixed rounded-lg text-label-sm font-label-md shadow-sm">
<span class="material-symbols-outlined text-[14px]" style="font-variation-settings: 'FILL' 1;">star</span>
<span class="">4.8</span>
</div>
</div>
</div>
<div class="p-4">
<div class="flex justify-between items-start mb-1">
<h3 class="font-title-lg text-title-lg text-on-surface">Ali Henna</h3>
<p class="text-berry-red font-title-md text-title-md">From ₹850</p>
</div>
<div class="flex items-center gap-1 text-on-surface-variant font-body-sm text-body-sm">
<span class="material-symbols-outlined text-[16px]">location_on</span>
<span class="">Colaba, Mumbai</span>
</div>

</div>
</div>
<!-- Artist Card 3 -->
<div class="bg-surface-container rounded-xl overflow-hidden artist-card-shadow group transition-all duration-300 hover:-translate-y-1 cursor-pointer">
<div class="relative aspect-[4/3] overflow-hidden">
<img alt="Bridal henna masterpiece" class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-110" data-alt="A breathtaking full-arm bridal henna design featuring intricate peacocks, mandalas, and floral vines. The lighting is dramatic yet soft, highlighting the craftsmanship and the richness of the natural dye. Set against a backdrop of traditional silk fabrics in warm rose and gold, the image radiates a sense of heritage, celebration, and premium artistry suitable for an elite wedding service platform." src="https://lh3.googleusercontent.com/aida-public/AB6AXuDT_1ayYXPSabDQP1eaqyvl62zcE8gGlcdFM2uLB8NhXeTjcmYvi3HrEiKhm6mfVxg2604Z-2qtWz-Wramji_nDYuwuL-EFMWXjQVI3Dd2BmF4rZdUuSE2CYOJrzjaMgS1f7Pu2Z7JPH89TaoaTwm5a0FplpeZixdCLl06BQUpclWCyrYlcftae0yxXAR6OBHuABkoSnsqTgffUMzxxBYza4aIvVIo745foYW5RowsYIXxbMSaxVqHxmvyZEcP0mi63dwbOLwrqUF0">
<div class="absolute top-3 right-3 flex flex-col gap-2">
<button class="p-2 bg-white/90 backdrop-blur-sm rounded-full shadow-md text-on-surface-variant active:scale-90 transition-transform">
<span class="material-symbols-outlined">favorite</span>
</button>
</div>
<div class="absolute bottom-3 left-3">
<div class="flex items-center gap-1 px-2 py-1 bg-tertiary-fixed text-on-tertiary-fixed rounded-lg text-label-sm font-label-md shadow-sm">
<span class="material-symbols-outlined text-[14px]" style="font-variation-settings: 'FILL' 1;">star</span>
<span class="">5.0</span>
</div>
</div>
</div>
<div class="p-4">
<div class="flex justify-between items-start mb-1">
<h3 class="font-title-lg text-title-lg text-on-surface">Priya Arts</h3>
<p class="text-berry-red font-title-md text-title-md">From ₹2,500</p>
</div>
<div class="flex items-center gap-1 text-on-surface-variant font-body-sm text-body-sm">
<span class="material-symbols-outlined text-[16px]">location_on</span>
<span class="">Juhu, Mumbai</span>
</div>

</div>
</div>
<!-- Artist Card 4 -->
<div class="bg-surface-container rounded-xl overflow-hidden artist-card-shadow group transition-all duration-300 hover:-translate-y-1 cursor-pointer">
<div class="relative aspect-[4/3] overflow-hidden">
<img alt="Modern minimalist henna" class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-110" data-alt="A modern minimalist henna design featuring delicate dots and geometric lines on fingers and the back of the hand. The aesthetic is clean and contemporary, shot in a high-key studio setting with bright, natural lighting. The skin tone is clear, and the background is a soft, warm blush. This image represents the modern side of the design system, merging traditional art with minimalist digital elegance." src="https://lh3.googleusercontent.com/aida-public/AB6AXuCko72_ORoOAwxZUn5U3gw0bsIq37NLykGWTR1ISKeiqKi-U8i94LrLquISEI2ldj97nNuj4eIjt5LeobckccqdDGHN6WBCByN03oLmTS4qW4pbr3ZNtEQ6lfcc-QI1fGr7i24FId8mFl6TuXmVDQAQe7_0BY53tah_Kjdw_iFYQ1KsceIbNzBFAaV9Bo-YEceTXitSgp8OPqxKxNxcuVkNRtVjDc_3GVcBf_CB70dIirFbDFuSx3hAI1ukvPeu0lgiXKio2m3TDsk">
<div class="absolute top-3 right-3 flex flex-col gap-2">
<button class="p-2 bg-white/90 backdrop-blur-sm rounded-full shadow-md text-on-surface-variant active:scale-90 transition-transform">
<span class="material-symbols-outlined">favorite</span>
</button>
</div>
<div class="absolute bottom-3 left-3">
<div class="flex items-center gap-1 px-2 py-1 bg-tertiary-fixed text-on-tertiary-fixed rounded-lg text-label-sm font-label-md shadow-sm">
<span class="material-symbols-outlined text-[14px]" style="font-variation-settings: 'FILL' 1;">star</span>
<span class="">4.7</span>
</div>
</div>
</div>
<div class="p-4">
<div class="flex justify-between items-start mb-1">
<h3 class="font-title-lg text-title-lg text-on-surface">Henna by Rahul</h3>
<p class="text-berry-red font-title-md text-title-md">From ₹700</p>
</div>
<div class="flex items-center gap-1 text-on-surface-variant font-body-sm text-body-sm">
<span class="material-symbols-outlined text-[16px]">location_on</span>
<span class="">Andheri East, Mumbai</span>
</div>

</div>
</div>
</section>
</main>
<!-- Bottom Navigation Bar (Concept 7) -->
<nav class="fixed bottom-0 left-0 right-0 z-[60]">
<!-- Concave Shell -->
<div class="relative bg-surface dark:bg-surface-dim h-20 nav-cutout shadow-[0_-4px_20px_rgba(34,25,25,0.08)] flex items-center justify-around px-4">
<!-- Left Tabs -->
<div class="flex flex-1 justify-around items-center">
<a class="flex flex-col items-center justify-center text-secondary transition-transform active:scale-90" href="#">
<span class="material-symbols-outlined text-[24px]">home</span>
<span class="font-label-sm text-label-sm mt-1">Home</span>
</a>
<a class="flex flex-col items-center justify-center text-berry-red bg-secondary-container/30 rounded-full p-2 transition-transform active:scale-90" href="#">
<span class="material-symbols-outlined text-[24px]" style="font-variation-settings: 'FILL' 1;">search</span>
<span class="font-label-sm text-label-sm mt-1">Search</span>
</a>
</div>
<!-- Spacer for FAB -->
<div class="w-20"></div>
<!-- Right Tabs -->
<div class="flex flex-1 justify-around items-center">
<a class="flex flex-col items-center justify-center text-secondary transition-transform active:scale-90" href="#">
<span class="material-symbols-outlined text-[24px]">calendar_today</span>
<span class="font-label-sm text-label-sm mt-1">Orders</span>
</a>
<a class="flex flex-col items-center justify-center text-secondary transition-transform active:scale-90" href="#">
<span class="material-symbols-outlined text-[24px]">person</span>
<span class="font-label-sm text-label-sm mt-1">Profile</span>
</a>
</div>
</div>
<!-- Floating Action Button (Brand Monogram) -->
<div class="absolute -top-7 left-1/2 -translate-x-1/2">
<div class="w-16 h-16 rounded-full bg-white flex items-center justify-center shadow-lg ring-2 ring-[#FFD700] ring-offset-0 active:scale-95 transition-transform overflow-hidden">
<img alt="Occasi Logo" class="w-10 h-10 object-contain" src="https://lh3.googleusercontent.com/aida-public/AB6AXuBvlAWa8QW2YC2RuiVSJwvgx_YQ2XnZJ3aegtKrIkZYGVh_ELEyK8rST_re6XGs29BxYhPBGzuikYfzOxD_9tg8jwa_vbxPq8GzeHdO6RnguTBTHQwGdOYGGpD3YD3OewXve2iY0_73psg14xTXaJV7f0LgP6fo_M2G3QuOLAGxb4eXXJzznJCmFeNqgIaH6_v7EGL5V9L06mj4vP4NJD67rru9UbdZb-D1h_HGnJb10qJlcg7q8yFXhd0Q8VNMmnbvqg0ZtDSaT0w">
</div>
</div>
</nav>
<script>
        // Simple micro-interactions
        document.querySelectorAll('button').forEach(btn => {
            btn.addEventListener('touchstart', function() {
                this.classList.add('scale-95');
            });
            btn.addEventListener('touchend', function() {
                this.classList.remove('scale-95');
            });
        });

        // Search highlight behavior
        const navItems = document.querySelectorAll('nav a');
        navItems.forEach(item => {
            item.addEventListener('click', function(e) {
                navItems.forEach(i => {
                    i.classList.remove('text-berry-red', 'bg-secondary-container/30', 'rounded-full', 'p-2');
                    i.classList.add('text-secondary');
                });
                this.classList.remove('text-secondary');
                this.classList.add('text-berry-red', 'bg-secondary-container/30', 'rounded-full', 'p-2');
            });
        });
    </script>




</body></html>
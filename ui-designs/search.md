Result state — 

<!DOCTYPE html><html class="light" lang="en" style=""><head>
<meta charset="utf-8">
<meta content="width=device-width, initial-scale=1.0" name="viewport">
<title>Occasi - Search Results</title>
<!-- Tailwind CSS -->
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<!-- Google Fonts: Manrope -->
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet">
<!-- Material Symbols -->
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet">
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet">
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "blush-surface": "#F4DDDD",
                        "secondary-container": "#fed2d2",
                        "on-primary-container": "#ffb4b5",
                        "primary-container": "#962d37",
                        "secondary-fixed-dim": "#e7bcbc",
                        "surface-tint": "#a53841",
                        "surface-bright": "#fff8f7",
                        "on-primary-fixed-variant": "#85202c",
                        "inverse-surface": "#382e2e",
                        "primary-fixed": "#ffdad9",
                        "on-primary-fixed": "#40000a",
                        "gold-accent": "#FFFFDDAF",
                        "on-primary-accent": "#D06D60",
                        "on-secondary-fixed": "#2c1515",
                        "surface-container": "#fceae9",
                        "on-primary": "#ffffff",
                        "on-tertiary": "#ffffff",
                        "tertiary-container": "#694f25",
                        "surface-variant": "#f0dede",
                        "surface": "#fff8f7",
                        "on-error-container": "#93000a",
                        "tertiary": "#4f3810",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "berry-red": "#962D37",
                        "tertiary-fixed": "#ffddae",
                        "on-secondary-container": "#7a5858",
                        "background": "#fff8f7",
                        "surface-container-highest": "#f0dede",
                        "muted-border": "#857373",
                        "on-tertiary-fixed": "#281800",
                        "on-error": "#ffffff",
                        "surface-dim": "#e7d6d5",
                        "on-secondary": "#ffffff",
                        "primary-fixed-dim": "#ffb3b4",
                        "secondary-fixed": "#ffdad9",
                        "primary": "#761522",
                        "on-background": "#221919",
                        "error-red": "#BA1A1A",
                        "warm-rose": "#FFF8F7",
                        "inverse-on-surface": "#ffedec",
                        "error-container": "#ffdad6",
                        "outline": "#8a7171",
                        "surface-container-high": "#f6e4e3",
                        "on-surface": "#221919",
                        "surface-container-low": "#fff0f0",
                        "on-tertiary-container": "#e6c28e",
                        "surface-container-lowest": "#ffffff",
                        "inverse-primary": "#ffb3b4",
                        "on-surface-variant": "#574242",
                        "secondary": "#775656",
                        "error": "#ba1a1a",
                        "tertiary-fixed-dim": "#e5c18d",
                        "outline-variant": "#ddc0bf",
                        "on-secondary-fixed-variant": "#5d3f3f"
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
                        "margin-mobile": "1rem",
                        "stack-lg": "2rem",
                        "margin-desktop": "2.5rem",
                        "gutter": "1rem"
                    },
                    "fontFamily": {
                        "title-lg": ["manrope"],
                        "headline-lg-mobile": ["manrope"],
                        "display-lg": ["manrope"],
                        "headline-lg": ["manrope"],
                        "body-sm": ["manrope"],
                        "title-md": ["manrope"],
                        "body-md": ["manrope"],
                        "label-md": ["manrope"],
                        "label-sm": ["manrope"]
                    },
                    "fontSize": {
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                        "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                        "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
                        "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
                        "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}]
                    }
                },
            },
        }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        body {
            background-color: #fff8f7;
            font-family: 'manrope', sans-serif;
            -webkit-tap-highlight-color: transparent;
        }
        .hide-scrollbar::-webkit-scrollbar {
            display: none;
        }
        .hide-scrollbar {
            -ms-overflow-style: none;
            scrollbar-width: none;
        }
    </style>
</head>
<body class="text-on-surface">
<!-- TopAppBar & Search Bar Container -->
<header class="fixed top-0 w-full z-50 bg-surface/80 backdrop-blur-md">
<div class="flex items-center px-margin-mobile h-16 w-full justify-between">
<div class="flex items-center gap-4 flex-1">
<button class="active:scale-95 transition-transform text-berry-red">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 0;">arrow_back</span>
</button>
<div class="relative flex-1">
<input autofocus="" class="w-full h-10 px-4 pl-10 rounded-xl bg-surface-variant border-none focus:ring-2 focus:ring-berry-red font-body-md text-body-md" placeholder="Search artists, designs..." type="text" value="Henna Designs">
<span class="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-on-surface-variant text-[20px]">search</span>
</div>
</div>

</div>
<!-- Filter Tabs -->
<div class="flex px-margin-mobile pb-3 gap-2 overflow-x-auto hide-scrollbar">
<button class="px-4 py-1.5 rounded-full bg-berry-red text-on-primary font-label-md text-label-md whitespace-nowrap">All Results</button>
<button class="px-4 py-1.5 rounded-full bg-surface-variant text-on-surface-variant font-label-md text-label-md whitespace-nowrap">Artists</button>
<button class="px-4 py-1.5 rounded-full bg-surface-variant text-on-surface-variant font-label-md text-label-md whitespace-nowrap">Designs</button>
<button class="px-4 py-1.5 rounded-full bg-surface-variant text-on-surface-variant font-label-md text-label-md whitespace-nowrap">Price Range</button>
</div>
</header>
<!-- Main Content Canvas -->
<main class="pt-32 pb-24 px-margin-mobile max-w-screen-md mx-auto space-y-stack-lg">
<!-- Artist Section: Rekha Henna Art -->
<section>
<div class="flex items-center justify-between mb-stack-md">
<h2 class="font-title-lg text-title-lg text-on-surface">Artists</h2>

</div>
<!-- Horizontal Artist Card (SCREEN_139 Style) -->
<div class="flex flex-col gap-4">
<div class="bg-surface-container-high rounded-xl p-4 flex gap-4 shadow-sm border border-outline-variant/30 hover:border-berry-red/30 transition-colors">
<div class="w-24 h-24 rounded-lg overflow-hidden flex-shrink-0">
<img class="w-full h-full object-cover" data-alt="A professional portrait of a South Asian henna artist in a brightly lit, modern studio. She is smiling warmly at the camera, wearing elegant traditional attire with modern minimalist accents. The background is a soft-focus warm rose interior with subtle heritage modernist patterns. The lighting is soft, airy, and premium." src="https://lh3.googleusercontent.com/aida-public/AB6AXuB_Lhej8TnyH1DR6PE_NQbmO0vnhzfTadyVshyRBGrjkZb6MkwX5Jxz3w3xEIPoU8cMQsDT1m_sy1aPn7xnDZVU6fjysVbhnQ6eCVa4jJajVcn1Usgc3MY6b-RPkq9U4WnvMHHJe6HS15GwdSBtkHCPmv_a2N6UsvE9WwqKCF0fH18yTawUvHP1Tu8dqlepfvA92ehLcjB3TKmO658UMIESn8Lsrfg8ph9qEP41slElTmKGAxOzpQFiR-O_Yh3N8dZvYCDVaDYSVf4">
</div>
<div class="flex-1 flex flex-col justify-between py-1">
<div>
<div class="flex justify-between items-start">
<h3 class="font-title-md text-title-md text-on-surface">Rekha Henna Art</h3>
<div class="flex items-center gap-1 bg-tertiary-fixed/40 px-2 py-0.5 rounded-full">
<span class="material-symbols-outlined text-[14px] text-tertiary" style="font-variation-settings: 'FILL' 1;">star</span>
<span class="font-label-sm text-label-sm text-tertiary">4.9</span>
</div>
</div>
<p class="font-body-sm text-body-sm text-on-surface-variant mt-1 line-clamp-2">Master of intricate mandala and bridal fusion designs. 12+ years of experience.</p>
</div>
<div class="flex items-center justify-between mt-2">
<span class="font-label-md text-label-md text-berry-red font-bold">From $120</span>
<button class="bg-berry-red text-on-primary px-4 py-1.5 rounded-lg font-label-md text-label-md active:scale-95 transition-transform">Book</button>
</div>
</div>
</div>
</div>
<div class="flex justify-center mt-4"><button class="text-berry-red font-label-md text-label-md">See More</button></div></section>
<!-- Design Section: Mandala Bloom -->
<section>
<div class="flex items-center justify-between mb-stack-md">
<h2 class="font-title-lg text-title-lg text-on-surface">Hand Designs</h2>

</div>
<!-- Design Grid (SCREEN_207 Style Mixed) -->
<div class="grid grid-cols-1 gap-stack-md">
<!-- Main Featured Design Card -->
<div class="group relative bg-surface-container rounded-2xl overflow-hidden shadow-md">
<div class="aspect-[16/9] w-full overflow-hidden">
<img class="w-full h-full object-cover group-hover:scale-105 transition-transform duration-500" data-alt="A breathtaking, ultra-detailed close-up of a Mandala Bloom henna design on a palm. The intricate patterns of the mandala are perfectly symmetrical, featuring fine lines, dots, and floral motifs in a rich berry red henna stain. The skin texture is realistic, and the lighting is warm and celebratory, evoking a premium heritage modernist aesthetic with soft bokeh backgrounds." src="https://lh3.googleusercontent.com/aida-public/AB6AXuB69DUFvOjve8LVcGfB9CaXgzoyxCAmujtbw8e30gPv3m8fgzIpyPDvO3sGoFssEn11b6fXJnPfLEjnbPv_-V13BVmqMmwSyDegZagiOBVLB8cTyjmS1DeyLBr4nnRcqi5yFoj-yChy9mWg9ZXrNN7DpRIaXvTCcaCr3aq04_JyAEnpZmyvn52vxqsKnjgarC8w2KAYwPwKCZ3zUtJDORDs31wdnftlV5SZNHBmIvv1jaA1PcTlavKJ0n5KNvvbyNCo4M1UbIdBqoM">
</div>
<button class="absolute top-4 right-4 w-10 h-10 rounded-full bg-surface/80 backdrop-blur-md flex items-center justify-center text-berry-red shadow-sm">
<span class="material-symbols-outlined">favorite</span>
</button>
<div class="p-4 bg-gradient-to-t from-black/20 to-transparent">
<div class="flex justify-between items-end">
<div>
<h3 class="font-headline-lg-mobile text-headline-lg-mobile text-on-surface">Mandala Bloom</h3>
<p class="font-body-md text-body-md text-on-surface-variant">Intricate bridal center-piece design</p>
</div>
<div class="text-right">
<p class="font-label-sm text-label-sm text-on-surface-variant">Est. Time</p>
<p class="font-title-md text-title-md text-berry-red">45 mins</p>
</div>
</div>
</div>
</div>
<!-- Secondary Design Pair in Bento style -->
<div class="grid grid-cols-2 gap-stack-md">
<div class="bg-surface-container rounded-xl overflow-hidden shadow-sm border border-outline-variant/20">
<div class="aspect-square">
<img class="w-full h-full object-cover" data-alt="A minimalist henna design stretching from the wrist to the fingers, featuring elegant swirling vines and tiny floral buds. The design is modern and clean, set against a pristine, warm-toned background. The lighting is crisp and editorial, highlighting the sharp contrast between the dark henna and the fair skin. Heritage modernist vibes." src="https://lh3.googleusercontent.com/aida-public/AB6AXuCduOqHtmAo8Y6u-_PlKL8YJMiDDu8cDbyw2idBCUX9C8qXsHtir9pBjgIlWMW4ljbmSlE6g1SNAZ56qUSJeAH-sVPK8K_c-8aLGRAQDchav33V2v2Vz2qATwRS2Eez_dJQXu6YcddDCDCVakfaOcOjY06FjrR8z5RxCPq2m9qb0E3p7Fzvrbmxdt4pK8s4vMVPghN7HyYUCKFdxZXcENCyRDY8HBTRwuA4us818fsS5EeSLGkOD0M2CGkbMbthM7eE-1G4_Avr25g">
</div>
<div class="p-3">
<h4 class="font-title-md text-title-md text-on-surface truncate">Floral Vine</h4>
<p class="font-label-sm text-label-sm text-on-surface-variant">$45.00</p>
</div>
</div>
<div class="bg-surface-container rounded-xl overflow-hidden shadow-sm border border-outline-variant/20">
<div class="aspect-square">
<img class="w-full h-full object-cover" data-alt="A geometric henna pattern on the back of a hand, combining traditional jaali lattices with contemporary sharp angles. The berry red pigment is vibrant against a soft-focus background of golden wedding textiles. High-end, sophisticated, and culturally rich photography for a premium service app." src="https://lh3.googleusercontent.com/aida-public/AB6AXuD036wZkcHwOzLNe7LKw_sDIPoTfi2kGGU4qjUM9vMDJA-B7max7Kilqo4nf5_M_6Oevx5e-2NyTWb_OEUgdNQz25YvRT39BRGXY_w2p-EvVF41wfn8bRj_It1Gas4YgAmm3Y1NiPM4VSUAPE6P_xosxOL3gU6EewjXJvUGCH7OkL_ueRbqQ-0q-CrtXhAaNyuhcTAGN3BzMXkqhyX2-0zDiyAETpl0DVHdAvvI7PRfMLhGcHv2XjJMUKX6XiAlxvIgoSIzMbeqYdk">
</div>
<div class="p-3">
<h4 class="font-title-md text-title-md text-on-surface truncate">Geometric Grid</h4>
<p class="font-label-sm text-label-sm text-on-surface-variant">$60.00</p>
</div>
</div>
</div>
</div>
<div class="flex justify-center mt-4"><button class="text-berry-red font-label-md text-label-md">See More</button></div></section><section class="">
<div class="flex items-center justify-between mb-stack-md">
<h2 class="font-title-lg text-title-lg text-on-surface">Feet Designs</h2>

</div>
<div class="grid grid-cols-2 gap-stack-md">
<div class="bg-surface-container rounded-xl overflow-hidden shadow-sm border border-outline-variant/20">
<div class="aspect-square">
<img class="w-full h-full object-cover" data-alt="Intricate henna design on feet" src="https://lh3.googleusercontent.com/aida-public/AB6AXuD036wZkcHwOzLNe7LKw_sDIPoTfi2kGGU4qjUM9vMDJA-B7max7Kilqo4nf5_M_6Oevx5e-2NyTWb_OEUgdNQz25YvRT39BRGXY_w2p-EvVF41wfn8bRj_It1Gas4YgAmm3Y1NiPM4VSUAPE6P_xosxOL3gU6EewjXJvUGCH7OkL_ueRbqQ-0q-CrtXhAaNyuhcTAGN3BzMXkqhyX2-0zDiyAETpl0DVHdAvvI7PRfMLhGcHv2XjJMUKX6XiAlxvIgoSIzMbeqYdk">
</div>
<div class="p-3">
<h4 class="font-title-md text-title-md text-on-surface truncate">Ankle Mandala</h4>
<p class="font-label-sm text-label-sm text-on-surface-variant">$55.00</p>
</div>
</div>
<div class="bg-surface-container rounded-xl overflow-hidden shadow-sm border border-outline-variant/20">
<div class="aspect-square">
<img class="w-full h-full object-cover" data-alt="Traditional feet henna" src="https://lh3.googleusercontent.com/aida-public/AB6AXuCduOqHtmAo8Y6u-_PlKL8YJMiDDu8cDbyw2idBCUX9C8qXsHtir9pBjgIlWMW4ljbmSlE6g1SNAZ56qUSJeAH-sVPK8K_c-8aLGRAQDchav33V2v2Vz2qATwRS2Eez_dJQXu6YcddDCDCVakfaOcOjY06FjrR8z5RxCPq2m9qb0E3p7Fzvrbmxdt4pK8s4vMVPghN7HyYUCKFdxZXcENCyRDY8HBTRwuA4us818fsS5EeSLGkOD0M2CGkbMbthM7eE-1G4_Avr25g">
</div>
<div class="p-3">
<h4 class="font-title-md text-title-md text-on-surface truncate">Bridal Feet</h4>
<p class="font-label-sm text-label-sm text-on-surface-variant">$75.00</p>
</div>
</div>
</div>
<div class="flex justify-center mt-4"><button class="text-berry-red font-label-md text-label-md">See More</button></div></section><section class="">
<div class="flex items-center justify-between mb-stack-md">
<h2 class="font-title-lg text-title-lg text-on-surface">Bridals</h2>

</div>
<div class="bg-surface-container-high rounded-xl p-4 flex gap-4 shadow-sm border border-outline-variant/30">
<div class="w-24 h-24 rounded-lg overflow-hidden flex-shrink-0">
<img class="w-full h-full object-cover" data-alt="Full bridal henna set" src="https://lh3.googleusercontent.com/aida-public/AB6AXuB69DUFvOjve8LVcGfB9CaXgzoyxCAmujtbw8e30gPv3m8fgzIpyPDvO3sGoFssEn11b6fXJnPfLEjnbPv_-V13BVmqMmwSyDegZagiOBVLB8cTyjmS1DeyLBr4nnRcqi5yFoj-yChy9mWg9ZXrNN7DpRIaXvTCcaCr3aq04_JyAEnpZmyvn52vxqsKnjgarC8w2KAYwPwKCZ3zUtJDORDs31wdnftlV5SZNHBmIvv1jaA1PcTlavKJ0n5KNvvbyNCo4M1UbIdBqoM">
</div>
<div class="flex-1 flex flex-col justify-between py-1">
<div>
<h3 class="font-title-md text-title-md text-on-surface">Royal Bridal Package</h3>
<p class="font-body-sm text-body-sm text-on-surface-variant mt-1">Full hands and feet coverage with premium stain.</p>
</div>
<div class="flex items-center justify-between mt-2">
<span class="font-label-md text-label-md text-berry-red font-bold">$250.00</span>
<button class="bg-berry-red text-on-primary px-4 py-1.5 rounded-lg font-label-md text-label-md">Details</button>
</div>
</div>
</div>
<div class="flex justify-center mt-4"><button class="text-berry-red font-label-md text-label-md">See More</button></div></section>
<!-- Suggested Search Chips -->
<section class="py-stack-md">
<h3 class="font-label-md text-label-md text-on-surface-variant uppercase tracking-wider mb-3">Suggested for you</h3>
<div class="flex flex-wrap gap-2">
<span class="px-4 py-2 bg-surface-container-high rounded-lg font-body-sm text-body-sm text-on-surface cursor-pointer hover:bg-berry-red/10 transition-colors">#BridalHenna</span>
<span class="px-4 py-2 bg-surface-container-high rounded-lg font-body-sm text-body-sm text-on-surface cursor-pointer hover:bg-berry-red/10 transition-colors">#Minimalist</span>
<span class="px-4 py-2 bg-surface-container-high rounded-lg font-body-sm text-body-sm text-on-surface cursor-pointer hover:bg-berry-red/10 transition-colors">#TraditionalArabian</span>
<span class="px-4 py-2 bg-surface-container-high rounded-lg font-body-sm text-body-sm text-on-surface cursor-pointer hover:bg-berry-red/10 transition-colors">#UrgentBooking</span>
</div>
</section>
</main>
<!-- BottomNavBar (SCREEN_184 Logic) -->
<nav class="fixed bottom-0 left-0 w-full z-50 bg-surface dark:bg-surface-dim shadow-[0_-4px_20px_rgba(34,25,25,0.08)] rounded-t-xl h-20">
<div class="flex justify-around items-center h-full px-4 pb-4">
<!-- Home -->
<a class="flex flex-col items-center justify-center text-secondary dark:text-on-secondary-container hover:bg-surface-container-high transition-colors px-4 py-2 rounded-xl active:scale-95 duration-200" href="#">
<span class="material-symbols-outlined text-[24px]">home</span>
<span class="font-label-md text-label-md mt-1">Home</span>
</a>
<!-- Search (Active) -->
<a class="flex flex-col items-center justify-center text-berry-red dark:text-primary-fixed-dim font-bold hover:bg-surface-container-high transition-colors px-4 py-2 rounded-xl active:scale-95 duration-200" href="#">
<span class="material-symbols-outlined text-[24px]" style="font-variation-settings: 'FILL' 1;">search</span>
<span class="font-label-md text-label-md mt-1">Search</span>
</a>
<!-- Orders -->
<a class="flex flex-col items-center justify-center text-secondary dark:text-on-secondary-container hover:bg-surface-container-high transition-colors px-4 py-2 rounded-xl active:scale-95 duration-200" href="#">
<span class="material-symbols-outlined text-[24px]">shopping_bag</span>
<span class="font-label-md text-label-md mt-1">Orders</span>
</a>
<!-- Profile -->
<a class="flex flex-col items-center justify-center text-secondary dark:text-on-secondary-container hover:bg-surface-container-high transition-colors px-4 py-2 rounded-xl active:scale-95 duration-200" href="#">
<span class="material-symbols-outlined text-[24px]">person</span>
<span class="font-label-md text-label-md mt-1">Profile</span>
</a>
</div>
</nav>
<script>
        // Micro-interactions for search focus
        document.addEventListener('DOMContentLoaded', () => {
            const searchInput = document.querySelector('input[type="text"]');
            
            // Subtle pulse effect on focus
            searchInput.addEventListener('focus', () => {
                searchInput.parentElement.classList.add('scale-[1.02]');
                searchInput.parentElement.classList.add('transition-transform');
            });
            
            searchInput.addEventListener('blur', () => {
                searchInput.parentElement.classList.remove('scale-[1.02]');
            });
        });
    </script>


</body></html>

Initial state — 

<!DOCTYPE html><html class="light" lang="en"><head>
<meta charset="utf-8">
<meta content="width=device-width, initial-scale=1.0" name="viewport">
<title>Occasi - Search</title>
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
                        "blush-surface": "#F4DDDD",
                        "secondary-container": "#fed2d2",
                        "on-primary-container": "#ffb4b5",
                        "primary-container": "#962d37",
                        "secondary-fixed-dim": "#e7bcbc",
                        "surface-tint": "#a53841",
                        "surface-bright": "#fff8f7",
                        "on-primary-fixed-variant": "#85202c",
                        "inverse-surface": "#382e2e",
                        "primary-fixed": "#ffdad9",
                        "on-primary-fixed": "#40000a",
                        "gold-accent": "#FFFFDDAF",
                        "on-primary-accent": "#D06D60",
                        "on-secondary-fixed": "#2c1515",
                        "surface-container": "#fceae9",
                        "on-primary": "#ffffff",
                        "on-tertiary": "#ffffff",
                        "tertiary-container": "#694f25",
                        "surface-variant": "#f0dede",
                        "surface": "#fff8f7",
                        "on-error-container": "#93000a",
                        "tertiary": "#4f3810",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "berry-red": "#962D37",
                        "tertiary-fixed": "#ffddae",
                        "on-secondary-container": "#7a5858",
                        "background": "#fff8f7",
                        "surface-container-highest": "#f0dede",
                        "muted-border": "#857373",
                        "on-tertiary-fixed": "#281800",
                        "on-error": "#ffffff",
                        "surface-dim": "#e7d6d5",
                        "on-secondary": "#ffffff",
                        "primary-fixed-dim": "#ffb3b4",
                        "secondary-fixed": "#ffdad9",
                        "primary": "#761522",
                        "on-background": "#221919",
                        "error-red": "#BA1A1A",
                        "warm-rose": "#FFF8F7",
                        "inverse-on-surface": "#ffedec",
                        "error-container": "#ffdad6",
                        "outline": "#8a7171",
                        "surface-container-high": "#f6e4e3",
                        "on-surface": "#221919",
                        "surface-container-low": "#fff0f0",
                        "on-tertiary-container": "#e6c28e",
                        "surface-container-lowest": "#ffffff",
                        "inverse-primary": "#ffb3b4",
                        "on-surface-variant": "#574242",
                        "secondary": "#775656",
                        "error": "#ba1a1a",
                        "tertiary-fixed-dim": "#e5c18d",
                        "outline-variant": "#ddc0bf",
                        "on-secondary-fixed-variant": "#5d3f3f"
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
                        "margin-mobile": "1rem",
                        "stack-lg": "2rem",
                        "margin-desktop": "2.5rem",
                        "gutter": "1rem"
                    },
                    "fontFamily": {
                        "title-lg": ["Manrope"],
                        "headline-lg-mobile": ["Manrope"],
                        "display-lg": ["Manrope"],
                        "headline-lg": ["Manrope"],
                        "body-sm": ["Manrope"],
                        "title-md": ["Manrope"],
                        "body-md": ["Manrope"],
                        "label-md": ["Manrope"],
                        "label-sm": ["Manrope"]
                    },
                    "fontSize": {
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                        "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                        "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
                        "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
                        "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}]
                    }
                },
            },
        }
    </script>
<style>
        body { font-family: 'Manrope', sans-serif; background-color: #fff8f7; color: #221919; }
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
            display: inline-block;
            vertical-align: middle;
        }
        .search-container:focus-within {
            border-color: #962D37;
            box-shadow: 0 0 0 1px #962D37;
        }
    </style>
</head>
<body class="flex flex-col min-h-screen">
<!-- TopAppBar -->
<header class="fixed top-0 w-full z-50 bg-surface/80 backdrop-blur-md px-margin-mobile h-16 flex items-center gap-4">
<button class="active:scale-95 transition-transform text-berry-red">
<span class="material-symbols-outlined">arrow_back</span>
</button>
<div class="flex-1">
<div class="search-container flex items-center bg-surface-container rounded-xl px-4 py-2.5 transition-all duration-300">
<span class="material-symbols-outlined text-on-surface-variant mr-3">search</span>
<input autofocus="" class="bg-transparent border-none focus:ring-0 w-full p-0 font-body-md text-body-md text-on-surface placeholder-on-surface-variant/60" placeholder="Search artists, designs..." type="text">
</div>
</div>

</header>
<!-- Content Canvas -->
<main class="flex-1 pt-24 pb-24 px-margin-mobile max-w-lg mx-auto w-full">
<!-- Friendly Empty Prompt -->
<div class="flex flex-col items-center justify-center text-center mb-stack-lg animate-in fade-in slide-in-from-bottom-4 duration-700">
<div class="w-20 h-20 bg-surface-container rounded-full flex items-center justify-center mb-4 text-berry-red/20">
<span class="material-symbols-outlined text-5xl" style="font-variation-settings: 'FILL' 0;">brush</span>
</div>
<h2 class="font-headline-lg-mobile text-headline-lg-mobile text-berry-red mb-2">Find your perfect design</h2>
<p class="font-body-md text-body-md text-on-surface-variant max-w-[280px]">Search for mehndi artists or browse trending cultural patterns.</p>
</div>
<!-- Recent Searches Section -->
<section class="mb-stack-lg animate-in fade-in slide-in-from-bottom-6 duration-1000 delay-150">
<div class="flex items-center justify-between mb-4">
<h3 class="font-title-md text-title-md text-on-surface">Recent Searches</h3>
<button class="font-label-md text-label-md text-berry-red">Clear All</button>
</div>
<ul class="space-y-1">
<li class="flex items-center justify-between py-3 hover:bg-surface-container-low transition-colors rounded-lg cursor-pointer">
<div class="flex items-center gap-3">
<span class="material-symbols-outlined text-on-surface-variant">history</span>
<span class="font-body-md text-body-md">Bridal Henna Packages</span>
</div>
<span class="material-symbols-outlined text-on-surface-variant/40 text-sm">close</span>
</li>
<li class="flex items-center justify-between py-3 hover:bg-surface-container-low transition-colors rounded-lg cursor-pointer">
<div class="flex items-center gap-3">
<span class="material-symbols-outlined text-on-surface-variant">history</span>
<span class="font-body-md text-body-md">Minimalist Finger Patterns</span>
</div>
<span class="material-symbols-outlined text-on-surface-variant/40 text-sm">close</span>
</li>
</ul>
</section>
<!-- Suggested for You Section -->
<section class="animate-in fade-in slide-in-from-bottom-8 duration-1000 delay-300">
<h3 class="font-title-md text-title-md text-on-surface mb-4">Suggested for You</h3>
<div class="flex flex-wrap gap-3">
<button class="px-5 py-2.5 bg-surface-container-high hover:bg-secondary-container transition-colors rounded-full font-label-md text-label-md text-on-secondary-container flex items-center gap-2">
<span class="material-symbols-outlined text-[18px]">auto_awesome</span>
                    Bridal
                </button>
<button class="px-5 py-2.5 bg-surface-container-high hover:bg-secondary-container transition-colors rounded-full font-label-md text-label-md text-on-secondary-container flex items-center gap-2">
<span class="material-symbols-outlined text-[18px]">palette</span>
                    Arabic
                </button>
<button class="px-5 py-2.5 bg-surface-container-high hover:bg-secondary-container transition-colors rounded-full font-label-md text-label-md text-on-secondary-container flex items-center gap-2">
<span class="material-symbols-outlined text-[18px]">border_color</span>
                    Minimalist
                </button>
<button class="px-5 py-2.5 bg-surface-container-high hover:bg-secondary-container transition-colors rounded-full font-label-md text-label-md text-on-secondary-container flex items-center gap-2">
<span class="material-symbols-outlined text-[18px]">history_edu</span>
                    Indo-Western
                </button>
<button class="px-5 py-2.5 bg-surface-container-high hover:bg-secondary-container transition-colors rounded-full font-label-md text-label-md text-on-secondary-container flex items-center gap-2">
<span class="material-symbols-outlined text-[18px]">groups</span>
                    Group Booking
                </button>
</div>
</section>
<!-- Visual Inspiration Card (Bento style) -->

</main>
<!-- BottomNavBar -->
<nav class="fixed bottom-0 left-0 w-full flex justify-around items-center px-4 pb-4 bg-surface dark:bg-surface-dim z-50 h-20 rounded-t-xl shadow-[0_-4px_20px_rgba(34,25,25,0.08)]">
<a class="flex flex-col items-center justify-center text-secondary dark:text-on-secondary-container hover:bg-surface-container-high transition-colors px-4 py-2 rounded-xl active:scale-95 duration-200 ease-in-out" href="#">
<span class="material-symbols-outlined">home</span>
<span class="font-label-md text-label-md">Home</span>
</a>
<a class="flex flex-col items-center justify-center text-berry-red dark:text-primary-fixed-dim font-bold hover:bg-surface-container-high transition-colors px-4 py-2 rounded-xl active:scale-95 duration-200 ease-in-out" href="#">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">search</span>
<span class="font-label-md text-label-md">Search</span>
</a>
<a class="flex flex-col items-center justify-center text-secondary dark:text-on-secondary-container hover:bg-surface-container-high transition-colors px-4 py-2 rounded-xl active:scale-95 duration-200 ease-in-out" href="#">
<span class="material-symbols-outlined">shopping_bag</span>
<span class="font-label-md text-label-md">Orders</span>
</a>
<a class="flex flex-col items-center justify-center text-secondary dark:text-on-secondary-container hover:bg-surface-container-high transition-colors px-4 py-2 rounded-xl active:scale-95 duration-200 ease-in-out" href="#">
<span class="material-symbols-outlined">person</span>
<span class="font-label-md text-label-md">Profile</span>
</a>
</nav>
<!-- Simple interaction script -->
<script>
        document.querySelector('input').addEventListener('focus', function() {
            this.parentElement.classList.add('ring-2', 'ring-berry-red/20');
        });
        document.querySelector('input').addEventListener('blur', function() {
            this.parentElement.classList.remove('ring-2', 'ring-berry-red/20');
        });
    </script>


</body></html>

Empty State — 

<!DOCTYPE html><html class="light" lang="en"><head>
<meta charset="utf-8">
<meta content="width=device-width, initial-scale=1.0" name="viewport">
<title>Occasi - No Search Results</title>
<!-- Google Fonts: Manrope -->
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet">
<!-- Material Symbols Outlined -->
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet">
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet">
<!-- Tailwind CSS -->
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "blush-surface": "#F4DDDD",
                        "secondary-container": "#fed2d2",
                        "on-primary-container": "#ffb4b5",
                        "primary-container": "#962d37",
                        "secondary-fixed-dim": "#e7bcbc",
                        "surface-tint": "#a53841",
                        "surface-bright": "#fff8f7",
                        "on-primary-fixed-variant": "#85202c",
                        "inverse-surface": "#382e2e",
                        "primary-fixed": "#ffdad9",
                        "on-primary-fixed": "#40000a",
                        "gold-accent": "#FFFFDDAF",
                        "on-primary-accent": "#D06D60",
                        "on-secondary-fixed": "#2c1515",
                        "surface-container": "#fceae9",
                        "on-primary": "#ffffff",
                        "on-tertiary": "#ffffff",
                        "tertiary-container": "#694f25",
                        "surface-variant": "#f0dede",
                        "surface": "#fff8f7",
                        "on-error-container": "#93000a",
                        "tertiary": "#4f3810",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "berry-red": "#962D37",
                        "tertiary-fixed": "#ffddae",
                        "on-secondary-container": "#7a5858",
                        "background": "#fff8f7",
                        "surface-container-highest": "#f0dede",
                        "muted-border": "#857373",
                        "on-tertiary-fixed": "#281800",
                        "on-error": "#ffffff",
                        "surface-dim": "#e7d6d5",
                        "on-secondary": "#ffffff",
                        "primary-fixed-dim": "#ffb3b4",
                        "secondary-fixed": "#ffdad9",
                        "primary": "#761522",
                        "on-background": "#221919",
                        "error-red": "#BA1A1A",
                        "warm-rose": "#FFF8F7",
                        "inverse-on-surface": "#ffedec",
                        "error-container": "#ffdad6",
                        "outline": "#8a7171",
                        "surface-container-high": "#f6e4e3",
                        "on-surface": "#221919",
                        "surface-container-low": "#fff0f0",
                        "on-tertiary-container": "#e6c28e",
                        "surface-container-lowest": "#ffffff",
                        "inverse-primary": "#ffb3b4",
                        "on-surface-variant": "#574242",
                        "secondary": "#775656",
                        "error": "#ba1a1a",
                        "tertiary-fixed-dim": "#e5c18d",
                        "outline-variant": "#ddc0bf",
                        "on-secondary-fixed-variant": "#5d3f3f"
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
                        "margin-mobile": "1rem",
                        "stack-lg": "2rem",
                        "margin-desktop": "2.5rem",
                        "gutter": "1rem"
                    },
                    "fontFamily": {
                        "title-lg": ["manrope"],
                        "headline-lg-mobile": ["manrope"],
                        "display-lg": ["manrope"],
                        "headline-lg": ["manrope"],
                        "body-sm": ["manrope"],
                        "title-md": ["manrope"],
                        "body-md": ["manrope"],
                        "label-md": ["manrope"],
                        "label-sm": ["manrope"]
                    },
                    "fontSize": {
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                        "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                        "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
                        "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
                        "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}]
                    }
                },
            },
        }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
            display: inline-block;
            vertical-align: middle;
        }
        body {
            background-color: #fff8f7;
            color: #221919;
            overflow-x: hidden;
        }
        .search-bar-transition {
            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
        }
        .faded-henna-bg {
            mask-image: radial-gradient(circle, rgba(0,0,0,1) 0%, rgba(0,0,0,0) 70%);
        }
    </style>
</head>
<body class="font-body-md text-body-md">
<!-- TopAppBar with SearchBar -->
<header class="fixed top-0 w-full z-50 bg-surface/80 backdrop-blur-md flex items-center h-20 px-margin-mobile">
<div class="flex items-center w-full gap-stack-md">
<button aria-label="Go back" class="active:scale-95 transition-transform text-berry-red">
<span class="material-symbols-outlined">arrow_back</span>
</button>
<div class="flex-1 relative group">
<div class="absolute inset-y-0 left-4 flex items-center pointer-events-none">
<span class="material-symbols-outlined text-secondary text-[20px]">search</span>
</div>
<input class="w-full bg-surface-variant border-none rounded-xl py-3 pl-12 pr-10 font-body-md text-on-surface focus:ring-2 focus:ring-berry-red/20 search-bar-transition" placeholder="Search artists or designs" type="text" value="Abstract Galaxy">
<button class="absolute inset-y-0 right-4 flex items-center text-secondary hover:text-berry-red">
<span class="material-symbols-outlined text-[20px]">close</span>
</button>
</div>

</div>
</header>
<!-- Main Content Canvas -->
<main class="min-h-screen pt-24 pb-24 px-margin-mobile flex flex-col items-center justify-center text-center">
<!-- Illustration Container -->
<div class="relative w-full max-w-[280px] mb-stack-lg animate-fade-in">
<!-- Asymmetric Henna Pattern Decor (SVG injected background via pseudo-pattern) -->
<div class="absolute inset-0 opacity-5 faded-henna-bg pointer-events-none" style="background-image: url('https://www.transparenttextures.com/patterns/az-subtle.png'); transform: scale(2);">
</div>
<div class="relative flex flex-col items-center">
<div class="w-32 h-32 rounded-full bg-surface-container flex items-center justify-center mb-6" style="transform: translate(3.62px, -3px);">
<span class="material-symbols-outlined text-berry-red text-[64px]" style="font-variation-settings: 'wght' 200;">heart_broken</span>
</div>
<h1 class="font-headline-lg-mobile text-headline-lg-mobile text-on-background mb-stack-sm">
                    No results found
                </h1>
<p class="font-body-md text-on-surface-variant max-w-[240px] mb-stack-lg">
                    Try searching for something else, like <span class="text-berry-red font-semibold">"Bridal"</span> or <span class="text-berry-red font-semibold">"Ali Henna"</span>.
                </p>
<!-- Action Button -->
<button class="bg-berry-red text-on-primary px-8 py-4 rounded-xl font-title-md text-title-md shadow-lg active:scale-95 transition-all hover:bg-primary transition-colors">
                    Browse All Artists
                </button>
</div>
</div>
<!-- Suggestions Grid (Optional Bento-ish Layout for discovery) -->
<div class="w-full max-w-md mt-stack-lg space-y-4">
<div class="flex items-center justify-between px-2">
<h3 class="font-title-md text-title-md text-on-surface">Trending Styles</h3>
<span class="material-symbols-outlined text-secondary">trending_up</span>
</div>
<div class="grid grid-cols-2 gap-4">
<div class="bg-surface-container-low rounded-xl p-4 flex items-center gap-3 active:scale-95 transition-transform cursor-pointer border border-transparent hover:border-berry-red/20">
<div class="bg-secondary-container w-10 h-10 rounded-lg flex items-center justify-center">
<span class="material-symbols-outlined text-berry-red">brush</span>
</div>
<span class="font-label-md text-label-md text-on-surface">Floral Art</span>
</div>
<div class="bg-surface-container-low rounded-xl p-4 flex items-center gap-3 active:scale-95 transition-transform cursor-pointer border border-transparent hover:border-berry-red/20">
<div class="bg-secondary-container w-10 h-10 rounded-lg flex items-center justify-center">
<span class="material-symbols-outlined text-berry-red">celebration</span>
</div>
<span class="font-label-md text-label-md text-on-surface">Wedding</span>
</div>
</div>
</div>
</main>
<!-- BottomNavBar matching JSON spec -->
<nav class="fixed bottom-0 left-0 w-full z-50 h-20 rounded-t-xl bg-surface dark:bg-surface-dim shadow-[0_-4px_20px_rgba(34,25,25,0.08)] flex justify-around items-center px-4 pb-4">
<!-- Home -->
<a class="flex flex-col items-center justify-center text-secondary dark:text-on-secondary-container hover:bg-surface-container-high transition-colors p-2 rounded-lg active:scale-95 duration-200" href="#">
<span class="material-symbols-outlined">home</span>
<span class="font-label-md text-label-md">Home</span>
</a>
<!-- Search (ACTIVE) -->
<a class="flex flex-col items-center justify-center text-berry-red dark:text-primary-fixed-dim font-bold hover:bg-surface-container-high transition-colors p-2 rounded-lg active:scale-95 duration-200" href="#">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">search</span>
<span class="font-label-md text-label-md">Search</span>
</a>
<!-- Orders -->
<a class="flex flex-col items-center justify-center text-secondary dark:text-on-secondary-container hover:bg-surface-container-high transition-colors p-2 rounded-lg active:scale-95 duration-200" href="#">
<span class="material-symbols-outlined">shopping_bag</span>
<span class="font-label-md text-label-md">Orders</span>
</a>
<!-- Profile -->
<a class="flex flex-col items-center justify-center text-secondary dark:text-on-secondary-container hover:bg-surface-container-high transition-colors p-2 rounded-lg active:scale-95 duration-200" href="#">
<span class="material-symbols-outlined">person</span>
<span class="font-label-md text-label-md">Profile</span>
</a>
</nav>
<script>
        // Simple micro-interaction for search input
        const searchInput = document.querySelector('input');
        searchInput.addEventListener('focus', () => {
            searchInput.parentElement.classList.add('scale-[1.02]');
        });
        searchInput.addEventListener('blur', () => {
            searchInput.parentElement.classList.remove('scale-[1.02]');
        });

        // Add visual interest with a small mouse-parallax on the empty state icon
        const emptyStateIcon = document.querySelector('.w-32.h-32');
        document.addEventListener('mousemove', (e) => {
            const xAxis = (window.innerWidth / 2 - e.pageX) / 50;
            const yAxis = (window.innerHeight / 2 - e.pageY) / 50;
            emptyStateIcon.style.transform = `translate(${xAxis}px, ${yAxis}px)`;
        });
    </script>


</body></html>
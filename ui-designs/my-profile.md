<!DOCTYPE html><html class="light" lang="en"><head>
<meta charset="utf-8">
<meta content="width=device-width, initial-scale=1.0" name="viewport">
<title>Occasi - My Profile</title>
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
                        "on-tertiary-fixed": "#281800",
                        "tertiary": "#4f3810",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "on-secondary-fixed-variant": "#5d3f3f",
                        "surface-bright": "#fff8f7",
                        "gold-accent": "#D4AF37",
                        "surface-variant": "#f0dede",
                        "surface-container": "#fceae9",
                        "tertiary-fixed": "#ffddae",
                        "error-container": "#ffdad6",
                        "surface-container-lowest": "#ffffff",
                        "on-primary-accent": "#D06D60",
                        "on-tertiary": "#ffffff",
                        "inverse-on-surface": "#ffedec",
                        "warm-rose": "#FFF8F7",
                        "muted-border": "#857373",
                        "on-error": "#ffffff",
                        "surface-container-high": "#f6e4e3",
                        "tertiary-container": "#694f25",
                        "primary-fixed-dim": "#ffb3b4",
                        "surface": "#fff8f7",
                        "blush-surface": "#F4DDDD",
                        "on-secondary-fixed": "#2c1515",
                        "background": "#fff8f7",
                        "tertiary-fixed-dim": "#e5c18d",
                        "on-primary": "#ffffff",
                        "secondary-fixed-dim": "#e7bcbc",
                        "error-red": "#BA1A1A",
                        "on-primary-fixed": "#40000a",
                        "outline": "#8a7171",
                        "berry-red": "#962D37",
                        "dusty-rose": "#D4958A",
                        "surface-container-low": "#fff0f0",
                        "on-surface-variant": "#574242",
                        "outline-variant": "#ddc0bf",
                        "secondary-container": "#fed2d2",
                        "on-surface": "#221919",
                        "inverse-surface": "#382e2e",
                        "on-background": "#221919",
                        "on-primary-container": "#ffb4b5",
                        "surface-dim": "#e7d6d5",
                        "secondary": "#775656",
                        "error": "#ba1a1a",
                        "on-secondary": "#ffffff",
                        "on-secondary-container": "#7a5858",
                        "primary": "#761522",
                        "on-tertiary-container": "#e6c28e",
                        "surface-container-highest": "#f0dede",
                        "primary-container": "#962d37",
                        "inverse-primary": "#ffb3b4",
                        "on-error-container": "#93000a",
                        "primary-fixed": "#ffdad9",
                        "secondary-fixed": "#ffdad9",
                        "surface-tint": "#a53841",
                        "on-primary-fixed-variant": "#85202c"
                    },
                    "borderRadius": {
                        "DEFAULT": "0.25rem",
                        "lg": "0.5rem",
                        "xl": "0.75rem",
                        "2xl": "1rem",
                        "full": "9999px"
                    },
                    "spacing": {
                        "stack-sm": "0.5rem",
                        "stack-md": "1rem",
                        "gutter": "1rem",
                        "margin-desktop": "2.5rem",
                        "stack-lg": "2rem",
                        "margin-mobile": "1rem"
                    },
                    "fontFamily": {
                        "label-sm": ["Manrope"],
                        "display-lg": ["Manrope"],
                        "body-md": ["Manrope"],
                        "title-md": ["Manrope"],
                        "title-lg": ["Manrope"],
                        "headline-lg-mobile": ["Manrope"],
                        "headline-lg": ["Manrope"],
                        "body-sm": ["Manrope"],
                        "label-md": ["Manrope"]
                    },
                    "fontSize": {
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                        "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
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
        .active-tab-icon {
            font-variation-settings: 'FILL' 1;
        }
        
        /* Custom curve for the floating monogram pill navigation */
        .nav-curve {
            position: absolute;
            top: 0;
            left: 50%;
            transform: translateX(-50%);
            width: 100px;
            height: 40px;
            background-color: #FFF8F7; /* Matches main bg */
            border-bottom-left-radius: 50px;
            border-bottom-right-radius: 50px;
            z-index: 10;
        }

        .monogram-container {
            position: absolute;
            top: -30px;
            left: 50%;
            transform: translateX(-50%);
            z-index: 20;
        }

        .custom-nav-blur {
            backdrop-filter: blur(8px);
        }
    </style>
</head>
<body class="bg-warm-rose text-on-surface font-body-md selection:bg-berry-red selection:text-white min-h-screen pb-32">
<!-- Header Section -->
<header class="pt-12 px-margin-mobile">
<h1 class="font-headline-lg-mobile text-headline-lg-mobile text-berry-red">Profile</h1>
</header>
<main class="mt-6 px-margin-mobile flex flex-col gap-stack-lg">
<!-- Profile Info Card -->
<section class="bg-surface-container-lowest rounded-2xl p-6 shadow-sm shadow-on-surface/5 flex items-center justify-between group active:scale-[0.98] transition-transform duration-200 cursor-pointer">
<div class="flex items-center gap-4">
<div class="w-16 h-16 rounded-full bg-blush-surface flex items-center justify-center text-berry-red overflow-hidden border border-outline-variant">
<span class="material-symbols-outlined text-3xl" style="font-variation-settings: 'FILL' 1;">person</span>
</div>
<div class="flex flex-col">
<span class="font-title-lg text-title-lg text-on-surface">1234567890</span>
<span class="font-body-sm text-body-sm text-on-surface-variant">Manage personal info</span>
</div>
</div>
<span class="material-symbols-outlined text-on-surface-variant group-hover:text-berry-red transition-colors">chevron_right</span>
</section>
<!-- Menu List Card -->
<nav class="bg-surface-container-lowest rounded-2xl overflow-hidden shadow-sm shadow-on-surface/5">
<ul class="divide-y divide-surface-variant">
<!-- My Services -->
<li class="">
<a class="flex items-center justify-between p-5 hover:bg-warm-rose transition-colors group" href="#">
<div class="flex items-center gap-4">
<span class="material-symbols-outlined text-on-surface-variant group-hover:text-primary transition-colors">event_note</span>
<span class="font-title-md text-title-md">My Services</span>
</div>
<span class="material-symbols-outlined text-outline-variant">chevron_right</span>
</a>
</li>
<!-- Saved -->
<li class="">
<a class="flex items-center justify-between p-5 hover:bg-warm-rose transition-colors group" href="#">
<div class="flex items-center gap-4">
<span class="material-symbols-outlined text-on-surface-variant group-hover:text-primary transition-colors">favorite</span>
<span class="font-title-md text-title-md">Saved</span>
</div>
<span class="material-symbols-outlined text-outline-variant">chevron_right</span>
</a>
</li>
<!-- Logout -->
<li class="">
<button class="w-full flex items-center justify-between p-5 hover:bg-error-container/20 transition-colors group text-berry-red">
<div class="flex items-center gap-4">
<span class="material-symbols-outlined">logout</span>
<span class="font-title-md text-title-md">Logout</span>
</div>
<span class="material-symbols-outlined text-outline-variant">chevron_right</span>
</button>
</li>
</ul>
</nav>
<!-- Aesthetic Placeholder Section -->

<section class="flex flex-col gap-4">
  <div class="flex items-center justify-between">
    <h2 class="font-title-lg text-title-lg text-on-surface">Recently Viewed Artists</h2>
    <button class="text-berry-red font-label-md text-label-md">View All</button>
  </div>
  <div class="flex gap-4 overflow-x-auto pb-2">
    <div class="flex-shrink-0 w-32 flex flex-col gap-2">
      <div class="w-32 h-32 rounded-2xl bg-surface-container-highest overflow-hidden border border-outline-variant">
        <img src="https://images.unsplash.com/photo-1590548784585-643d2b9f2925?q=80&amp;w=200&amp;h=200&amp;auto=format&amp;fit=crop" alt="Artist" class="w-full h-full object-cover">
      </div>
      <div class="flex flex-col">
        <span class="font-title-md text-label-md truncate">Priya Sharma</span>
        <span class="font-body-sm text-label-sm text-on-surface-variant">Bridal Specialist</span>
      </div>
    </div>
    <div class="flex-shrink-0 w-32 flex flex-col gap-2">
      <div class="w-32 h-32 rounded-2xl bg-surface-container-highest overflow-hidden border border-outline-variant">
        <img src="data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI0MDAiIGhlaWdodD0iMzAwIj48cmVjdCB3aWR0aD0iNDAwIiBoZWlnaHQ9IjMwMCIgcng9IjgiIGZpbGw9IiNlOGVhZWQiLz48cGF0aCBkPSJNMTcwIDEzMCBsMzAgNDAgbDIwLTE1IGw0MCA1NSBIMTQweiIgZmlsbD0iI2JkYzFjNiIvPjxjaXJjbGUgY3g9IjI1MCIgY3k9IjEyMCIgcj0iMTgiIGZpbGw9IiNiZGMxYzYiLz48L3N2Zz4=" alt="Artist" class="w-full h-full object-cover">
      </div>
      <div class="flex flex-col">
        <span class="font-title-md text-label-md truncate">Ananya Iyer</span>
        <span class="font-body-sm text-label-sm text-on-surface-variant">Contemporary Art</span>
      </div>
    </div>
    <div class="flex-shrink-0 w-32 flex flex-col gap-2">
      <div class="w-32 h-32 rounded-2xl bg-surface-container-highest overflow-hidden border border-outline-variant">
        <img src="https://images.unsplash.com/photo-1599420186946-7b6fb4e297f0?q=80&amp;w=200&amp;h=200&amp;auto=format&amp;fit=crop" alt="Artist" class="w-full h-full object-cover">
      </div>
      <div class="flex flex-col">
        <span class="font-title-md text-label-md truncate">Zoya Khan</span>
        <span class="font-body-sm text-label-sm text-on-surface-variant">Minimalist Designs</span>
      </div>
    </div>
  </div>
</section></main>
<!-- Floating Monogram Pill Navigation Bar -->
<nav class="fixed bottom-0 left-0 w-full z-50">
<!-- The Wide U Arc Container -->
<div class="relative h-20 bg-dusty-rose flex items-center justify-around px-2 pb-2">
<!-- Monogram Arc Cutout (Simulated with SVG to match the Concept 7 "Wide U") -->
<div class="absolute -top-1 left-1/2 -translate-x-1/2 w-[110px]">
<svg class="w-full" fill="none" viewBox="0 0 100 40" xmlns="http://www.w3.org/2000/svg">
<path d="M0 0C20 0 25 35 50 35C75 35 80 0 100 0H0Z" fill="#FFF8F7"></path>
</svg>
</div>
<!-- Elevated Brand 'O' Logo -->
<div class="monogram-container">
<div class="w-16 h-16 bg-dusty-rose rounded-full border-[3px] border-gold-accent flex items-center justify-center shadow-lg active:scale-95 transition-transform cursor-pointer"><img src="https://lh3.googleusercontent.com/aida/AP1WRLsWTreJkc89ID1n1qcXmu7bJBKKpcYJQAZ60br9oRKuvkabST6QOVP3J8nH_pr2p1a_FjULEltwpK4w0l6aw97o4fIjbWQ9_ZA2qS_SY9vXeNTXwyRb-okXIy56Ame4krzmPpQjK0ExzN60oBhhmMs6PH1Z9N4VJh1RYvXhyRt7AzOjrRPK2oNNX71AM3lO70QiZ5SlrWrsfHYRF7AZGlFKg3zVJAGa2l3kYwSG8VDJ9vYuH1aCrWQh1uY" alt="Occasi Monogram" class="w-full h-full rounded-full object-cover"></div>
</div>
<!-- Left Icons -->
<div class="flex-1 flex justify-around items-center">
<div class="flex flex-col items-center gap-1 group cursor-pointer">
<span class="material-symbols-outlined text-white/80 group-hover:text-white transition-colors">home</span>
<span class="text-white/80 font-label-sm text-label-sm group-hover:text-white">Home</span>
</div>
<div class="flex flex-col items-center gap-1 group cursor-pointer">
<span class="material-symbols-outlined text-white/80 group-hover:text-white transition-colors">search</span>
<span class="text-white/80 font-label-sm text-label-sm group-hover:text-white">Search</span>
</div>
</div>
<!-- Space for Center Logo -->
<div class="w-20"></div>
<!-- Right Icons -->
<div class="flex-1 flex justify-around items-center">
<div class="flex flex-col items-center gap-1 group cursor-pointer">
<span class="material-symbols-outlined text-white/80 group-hover:text-white transition-colors">shopping_bag</span>
<span class="text-white/80 font-label-sm text-label-sm group-hover:text-white">Orders</span>
</div>
<!-- Active Tab: Profile -->
<div class="flex flex-col items-center gap-1">
<div class="bg-white rounded-xl p-2 px-4 shadow-md flex flex-col items-center">
<span class="material-symbols-outlined text-berry-red active-tab-icon">person</span>
<span class="text-berry-red font-label-sm text-[10px] font-bold">Profile</span>
</div>
</div>
</div>
</div>
</nav>
<script>
        // Simple haptic-like feedback on menu items
        document.querySelectorAll('a, button').forEach(el => {
            el.addEventListener('touchstart', () => {
                if ('vibrate' in navigator) navigator.vibrate(5);
            });
        });
    </script>






</body></html>
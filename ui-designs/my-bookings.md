<!DOCTYPE html><html class="light" lang="en" style=""><head>
<meta charset="utf-8">
<meta content="width=device-width, initial-scale=1.0" name="viewport">
<title>Occasi - My Services</title>
<!-- Google Fonts: Manrope -->
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet">
<!-- Material Symbols -->
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet">
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "error": "#ba1a1a",
                        "surface-container": "#fceae9",
                        "warm-rose": "#FFF8F7",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "on-primary-accent": "#D06D60",
                        "error-container": "#ffdad6",
                        "blush-surface": "#F4DDDD",
                        "tertiary-fixed": "#ffddae",
                        "surface-container-high": "#f6e4e3",
                        "on-tertiary-fixed": "#281800",
                        "surface-container-low": "#fff0f0",
                        "surface-variant": "#f0dede",
                        "secondary-fixed": "#ffdad9",
                        "secondary-container": "#fed2d2",
                        "primary-fixed-dim": "#ffb3b4",
                        "on-secondary-fixed-variant": "#5d3f3f",
                        "inverse-surface": "#382e2e",
                        "surface-container-highest": "#f0dede",
                        "on-primary-container": "#ffb4b5",
                        "tertiary-fixed-dim": "#e5c18d",
                        "error-red": "#BA1A1A",
                        "primary": "#761522",
                        "primary-fixed": "#ffdad9",
                        "on-surface-variant": "#574242",
                        "on-primary-fixed": "#40000a",
                        "surface-container-lowest": "#ffffff",
                        "berry-red": "#962D37",
                        "on-error-container": "#93000a",
                        "surface-bright": "#fff8f7",
                        "secondary": "#775656",
                        "muted-border": "#857373",
                        "on-secondary-fixed": "#2c1515",
                        "primary-container": "#962d37",
                        "on-error": "#ffffff",
                        "on-primary-fixed-variant": "#85202c",
                        "tertiary": "#4f3810",
                        "on-secondary-container": "#7a5858",
                        "on-secondary": "#ffffff",
                        "secondary-fixed-dim": "#e7bcbc",
                        "surface": "#fff8f7",
                        "on-primary": "#ffffff",
                        "on-tertiary": "#ffffff",
                        "gold-accent": "#FFFFDDAF",
                        "inverse-primary": "#ffb3b4",
                        "background": "#fff8f7",
                        "outline": "#8a7171",
                        "on-tertiary-container": "#e6c28e",
                        "outline-variant": "#ddc0bf",
                        "surface-dim": "#e7d6d5",
                        "on-background": "#221919",
                        "tertiary-container": "#694f25",
                        "on-surface": "#221919",
                        "inverse-on-surface": "#ffedec",
                        "surface-tint": "#a53841",
                        "dusty-rose": "#D4958A"
                    },
                    "borderRadius": {
                        "DEFAULT": "0.25rem",
                        "lg": "0.5rem",
                        "xl": "0.75rem",
                        "full": "9999px"
                    },
                    "spacing": {
                        "stack-lg": "2rem",
                        "gutter": "1rem",
                        "margin-mobile": "1rem",
                        "margin-desktop": "2.5rem",
                        "stack-sm": "0.5rem",
                        "stack-md": "1rem"
                    },
                    "fontFamily": {
                        "label-sm": ["manrope"],
                        "display-lg": ["manrope"],
                        "headline-lg-mobile": ["manrope"],
                        "body-md": ["manrope"],
                        "label-md": ["manrope"],
                        "headline-lg": ["manrope"],
                        "body-sm": ["manrope"],
                        "title-md": ["manrope"],
                        "title-lg": ["manrope"]
                    },
                    "fontSize": {
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                        "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
                        "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
                        "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
                        "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}]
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
            font-family: 'Manrope', sans-serif;
            -webkit-tap-highlight-color: transparent;
        }
        .active-tab-indicator {
            position: absolute;
            bottom: 0;
            left: 0;
            height: 2px;
            background-color: #962D37;
            transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
        }
    
        .monogram-container {
            position: absolute;
            top: -30px;
            left: 50%;
            transform: translateX(-50%);
            z-index: 20;
        }
        .active-tab-icon {
            font-variation-settings: 'FILL' 1;
        }
      </style>
</head>
<body class="bg-warm-rose text-on-surface min-h-screen flex flex-col">
<!-- TopAppBar -->
<!-- Main Content Canvas -->
<main class="flex-grow pb-24 px-margin-mobile flex flex-col">
<!-- Tab Switcher -->
<div class="flex items-center justify-center py-6 mb-stack-lg">
    <h1 class="font-headline-lg-mobile text-headline-lg-mobile text-on-surface">My Bookings</h1>
</div>
<!-- Empty State Container -->
<div class="flex-grow flex flex-col items-center justify-center text-center px-8 animate-in fade-in slide-in-from-bottom-4 duration-700">
<!-- Large Calendar Icon -->
<div class="w-24 h-24 bg-blush-surface rounded-full flex items-center justify-center mb-stack-md">
<span class="material-symbols-outlined text-primary text-5xl" data-icon="event_note" style="font-variation-settings: 'wght' 200;">event_note</span>
</div>
<!-- Headline -->
<h2 class="font-headline-lg-mobile text-headline-lg-mobile text-on-surface mb-2">No bookings yet</h2>
<!-- Subtext -->
<p class="font-body-sm text-body-sm text-on-surface-variant mb-stack-lg max-w-[240px]">
                Browse designs and book your first service
            </p>
<!-- Primary Action Button -->
<button class="bg-berry-red text-on-primary px-8 py-3 rounded-xl font-title-md text-title-md shadow-sm active:scale-95 transition-transform duration-200">
                Browse Designs
            </button>
</div>
<!-- Aesthetic Backdrop Decor (Subtle) -->
<div class="fixed inset-0 pointer-events-none -z-10 flex items-center justify-center overflow-hidden">
<div class="w-[500px] h-[500px] bg-secondary-container/10 rounded-full blur-3xl opacity-50"></div>
</div>
</main>
<!-- Bottom Navigation Bar (Identical to Concept 7 Implementation) -->
<nav class="fixed bottom-0 left-0 w-full z-50">
<div class="relative h-20 bg-dusty-rose flex items-center justify-around px-2 pb-2">
<!-- The "Wide U" Arc Cutout -->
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
<!-- Active Tab: Orders (represents Services on this screen) -->
<div class="flex flex-col items-center gap-1">
<div class="bg-white rounded-xl p-2 px-4 shadow-md flex flex-col items-center">
<span class="material-symbols-outlined text-berry-red active-tab-icon" style="font-variation-settings: 'FILL' 1;">shopping_bag</span>
<span class="text-berry-red font-label-sm text-[10px] font-bold">Orders</span>
</div>
</div>
<div class="flex flex-col items-center gap-1 group cursor-pointer">
<span class="material-symbols-outlined text-white/80 group-hover:text-white transition-colors">person</span>
<span class="text-white/80 font-label-sm text-label-sm group-hover:text-white">Profile</span>
</div>
</div>
</div>
</nav>
<script>
        function switchTab(tab) {
            const bookingsBtn = document.getElementById('bookings-tab');
            const ordersBtn = document.getElementById('orders-tab');
            const indicator = document.getElementById('tab-indicator');

            if (tab === 'bookings') {
                bookingsBtn.classList.add('text-primary');
                bookingsBtn.classList.remove('text-on-surface-variant');
                ordersBtn.classList.remove('text-primary');
                ordersBtn.classList.add('text-on-surface-variant');
                indicator.style.transform = 'translateX(0%)';
            } else {
                ordersBtn.classList.add('text-primary');
                ordersBtn.classList.remove('text-on-surface-variant');
                bookingsBtn.classList.remove('text-primary');
                bookingsBtn.classList.add('text-on-surface-variant');
                indicator.style.transform = 'translateX(100%)';
            }
            
            // Haptic feedback simulation
            if (window.navigator.vibrate) {
                window.navigator.vibrate(5);
            }
        }
    </script>






</body></html>
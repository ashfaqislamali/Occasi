<!DOCTYPE html><html class="light" lang="en"><head>
<meta charset="utf-8">
<meta content="width=device-width, initial-scale=1.0" name="viewport">
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet">
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet">
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet">
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "inverse-on-surface": "#ffedec",
                        "tertiary-container": "#694f25",
                        "on-error": "#ffffff",
                        "warm-rose": "#FFF8F7",
                        "muted-border": "#857373",
                        "surface-container-high": "#f6e4e3",
                        "blush-surface": "#F4DDDD",
                        "primary-fixed-dim": "#ffb3b4",
                        "surface": "#fff8f7",
                        "on-tertiary-fixed": "#281800",
                        "surface-bright": "#fff8f7",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "on-secondary-fixed-variant": "#5d3f3f",
                        "tertiary": "#4f3810",
                        "tertiary-fixed": "#ffddae",
                        "error-container": "#ffdad6",
                        "surface-variant": "#f0dede",
                        "gold-accent": "#FFFFDDAF",
                        "surface-container": "#fceae9",
                        "on-tertiary": "#ffffff",
                        "surface-container-lowest": "#ffffff",
                        "on-primary-accent": "#D06D60",
                        "on-primary-container": "#ffb4b5",
                        "surface-dim": "#e7d6d5",
                        "secondary": "#775656",
                        "error": "#ba1a1a",
                        "on-secondary": "#ffffff",
                        "primary": "#761522",
                        "on-tertiary-container": "#e6c28e",
                        "surface-container-highest": "#f0dede",
                        "primary-container": "#962d37",
                        "on-secondary-container": "#7a5858",
                        "surface-tint": "#a53841",
                        "on-primary-fixed-variant": "#85202c",
                        "on-error-container": "#93000a",
                        "inverse-primary": "#ffb3b4",
                        "secondary-fixed": "#ffdad9",
                        "primary-fixed": "#ffdad9",
                        "background": "#fff8f7",
                        "tertiary-fixed-dim": "#e5c18d",
                        "on-secondary-fixed": "#2c1515",
                        "on-primary-fixed": "#40000a",
                        "error-red": "#BA1A1A",
                        "outline": "#8a7171",
                        "secondary-fixed-dim": "#e7bcbc",
                        "on-primary": "#ffffff",
                        "outline-variant": "#ddc0bf",
                        "on-surface-variant": "#574242",
                        "secondary-container": "#fed2d2",
                        "surface-container-low": "#fff0f0",
                        "berry-red": "#962D37",
                        "on-background": "#221919",
                        "inverse-surface": "#382e2e",
                        "on-surface": "#221919"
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
                        "gutter": "1rem",
                        "margin-desktop": "2.5rem",
                        "stack-lg": "2rem",
                        "margin-mobile": "1rem"
                    },
                    "fontFamily": {
                        "display-lg": ["Manrope"],
                        "body-md": ["Manrope"],
                        "title-md": ["Manrope"],
                        "title-lg": ["Manrope"],
                        "headline-lg-mobile": ["Manrope"],
                        "label-sm": ["Manrope"],
                        "label-md": ["Manrope"],
                        "body-sm": ["Manrope"],
                        "headline-lg": ["Manrope"]
                    },
                    "fontSize": {
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                        "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
                        "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
                        "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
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
        body {
            background-color: #FFF8F7;
            -webkit-tap-highlight-color: transparent;
        }
        .empty-state-card {
            background: radial-gradient(circle at center, #F4DDDD 0%, #FFF8F7 100%);
        }
    </style>
</head>
<body class="font-body-md text-on-background selection:bg-blush-surface">
<!-- Top App Bar -->
<header class="fixed top-0 w-full z-50 bg-surface/80 backdrop-blur-md">
<div class="flex justify-between items-center px-margin-mobile h-16 w-full max-w-7xl mx-auto">
<button class="w-10 h-10 flex items-center justify-center hover:opacity-80 transition-opacity active:scale-95 duration-200">
<span class="material-symbols-outlined text-on-surface" data-icon="arrow_back">arrow_back</span>
</button>
<h1 class="font-title-lg text-title-lg text-on-surface tracking-tight">Saved</h1>
<div class="w-10"></div> <!-- Spacer to center title -->
</div>
</header>
<!-- Main Content: Empty State Canvas -->
<main class="min-h-screen pt-24 pb-32 flex flex-col items-center justify-center px-margin-mobile">
<div class="w-full max-w-md flex flex-col items-center text-center">
<!-- Reference Image Context for Layout -->
<div class="relative mb-stack-lg group">
<div class="absolute inset-0 bg-primary/5 rounded-full scale-150 blur-3xl opacity-50"></div>
<div class="relative w-48 h-48 rounded-full bg-blush-surface flex items-center justify-center mb-stack-md transition-transform duration-700 hover:scale-105">
<span class="material-symbols-outlined text-berry-red text-8xl" data-icon="favorite" style="font-variation-settings: 'FILL' 1;">favorite</span>
</div>
</div>
<!-- Empty State Typography -->
<h2 class="font-headline-lg-mobile text-headline-lg-mobile text-primary mb-2">No saved items yet</h2>
<p class="font-body-md text-on-surface-variant max-w-[280px] mb-stack-lg">
                Browse and save items you love to find them easily later when you're ready to book.
            </p>
<!-- Primary Action -->
<button class="bg-berry-red text-on-primary font-title-md text-title-md px-10 py-4 rounded-xl shadow-lg hover:brightness-110 active:scale-95 transition-all duration-200">
                Explore Artists
            </button>
<!-- Decorative Visual reference to heritage style -->

</div>
</main>
<!-- Bottom Navigation Bar (Concept 7) -->

<!-- Micro-interaction Scripts -->
<script>
        document.addEventListener('DOMContentLoaded', () => {
            const exploreBtn = document.querySelector('button.bg-berry-red');
            exploreBtn.addEventListener('click', () => {
                exploreBtn.innerHTML = '<span class="flex items-center gap-2"><svg class="animate-spin h-5 w-5 text-white" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg> Finding Inspiration...</span>';
                setTimeout(() => {
                    exploreBtn.innerHTML = 'Explore Artists';
                }, 2000);
            });

            // Back button logic
            const backBtn = document.querySelector('button .material-symbols-outlined[data-icon="arrow_back"]').parentElement;
            backBtn.addEventListener('click', () => {
                window.history.back();
            });
        });
    </script>


</body></html>
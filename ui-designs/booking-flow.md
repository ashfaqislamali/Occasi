Step 1 —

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


Step 2 —

<!DOCTYPE html>

<html lang="en" style=""><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>Book Mehndi - Your Details</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
    tailwind.config = {
      darkMode: "class",
      theme: {
        extend: {
          "colors": {
            "on-error-container": "#93000a",
            "surface-container-low": "#fff0f0",
            "surface-tint": "#a53841",
            "on-primary-accent": "#D06D60",
            "tertiary-fixed-dim": "#e5c18d",
            "muted-border": "#857373",
            "inverse-on-surface": "#ffedec",
            "error": "#ba1a1a",
            "on-secondary": "#ffffff",
            "surface-dim": "#e7d6d5",
            "on-tertiary": "#ffffff",
            "primary": "#761522",
            "on-background": "#221919",
            "inverse-surface": "#382e2e",
            "tertiary-container": "#694f25",
            "blush-surface": "#F4DDDD",
            "on-tertiary-container": "#e6c28e",
            "background": "#fff8f7",
            "tertiary": "#4f3810",
            "primary-container": "#962d37",
            "secondary-container": "#fed2d2",
            "surface": "#fff8f7",
            "on-error": "#ffffff",
            "on-primary-fixed": "#40000a",
            "outline": "#8a7171",
            "on-secondary-fixed-variant": "#5d3f3f",
            "on-primary-fixed-variant": "#85202c",
            "tertiary-fixed": "#ffddae",
            "outline-variant": "#ddc0bf",
            "surface-container-lowest": "#ffffff",
            "on-secondary-container": "#7a5858",
            "on-primary-container": "#ffb4b5",
            "surface-bright": "#fff8f7",
            "warm-rose": "#FFF8F7",
            "on-tertiary-fixed-variant": "#5b421a",
            "on-secondary-fixed": "#2c1515",
            "inverse-primary": "#ffb3b4",
            "surface-variant": "#f0dede",
            "primary-fixed": "#ffdad9",
            "on-surface-variant": "#574242",
            "surface-container": "#fceae9",
            "secondary-fixed-dim": "#e7bcbc",
            "primary-fixed-dim": "#ffb3b4",
            "error-red": "#BA1A1A",
            "berry-red": "#962D37",
            "surface-container-high": "#f6e4e3",
            "secondary": "#775656",
            "gold-accent": "#FFFFDDAF",
            "on-surface": "#221919",
            "surface-container-highest": "#f0dede",
            "secondary-fixed": "#ffdad9",
            "on-tertiary-fixed": "#281800",
            "on-primary": "#ffffff",
            "error-container": "#ffdad6"
          },
          "borderRadius": {
            "DEFAULT": "0.25rem",
            "lg": "0.5rem",
            "xl": "0.75rem",
            "full": "9999px"
          },
          "spacing": {
            "stack-lg": "2rem",
            "margin-desktop": "2.5rem",
            "gutter": "1rem",
            "stack-sm": "0.5rem",
            "stack-md": "1rem",
            "margin-mobile": "1rem"
          },
          "fontFamily": {
            "title-md": ["Manrope"],
            "label-sm": ["Manrope"],
            "headline-lg": ["Manrope"],
            "label-md": ["Manrope"],
            "body-sm": ["Manrope"],
            "display-lg": ["Manrope"],
            "title-lg": ["Manrope"],
            "headline-lg-mobile": ["Manrope"],
            "body-md": ["Manrope"]
          },
          "fontSize": {
            "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
            "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
            "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
            "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
            "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
            "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
            "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
            "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
            "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}]
          }
        },
      },
    }
  </script>
<style>
    body {
      background-color: #fff8f7;
      color: #221919;
      font-family: 'Manrope', sans-serif;
      -webkit-tap-highlight-color: transparent;
    }
    .material-symbols-outlined {
      font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
    }
    .custom-scrollbar::-webkit-scrollbar {
      width: 4px;
    }
    .custom-scrollbar::-webkit-scrollbar-thumb {
      background: #f0dede;
      border-radius: 10px;
    }
    .form-input-focus:focus-within {
      border-color: #962D37;
      box-shadow: 0 0 0 1px #962D37;
    }
    .glass-effect {
      backdrop-filter: blur(12px);
      -webkit-backdrop-filter: blur(12px);
    }
  </style>
</head>
<body class="bg-background min-h-screen flex flex-col items-center">
<!-- TopAppBar -->
<header class="fixed top-0 w-full z-50 bg-warm-rose/80 dark:bg-surface/80 backdrop-blur-md flex items-center justify-between px-margin-mobile h-16 transition-all duration-200 border-b border-muted-border/10">
<div class="flex items-center gap-stack-sm hover:opacity-80 transition-opacity cursor-pointer active:scale-95 duration-200 transition-transform">
<span class="material-symbols-outlined text-primary font-title-lg text-title-lg" data-icon="arrow_back">arrow_back</span>
<h1 class="font-title-lg text-title-lg text-primary">Book Mehndi</h1>
</div>
<span class="font-label-md text-label-md text-on-surface-variant">Step 2 of 3</span>
</header>
<main class="w-full max-w-md px-margin-mobile pt-20 pb-32 flex flex-col gap-stack-lg">
<!-- Design Summary Card (Bento Style) -->
<section class="bg-surface-container-lowest rounded-xl p-stack-md flex gap-stack-md items-center shadow-sm border border-muted-border/20">
<div class="w-20 h-20 rounded-lg overflow-hidden shrink-0 bg-surface-container rounded-xl">
<img class="w-full h-full object-cover" data-alt="A detailed close-up of intricate Mehndi henna designs on a hand, featuring floral patterns and fine lines. The background shows soft, warm rose petals creating a luxurious and traditional South Asian festive atmosphere. The lighting is soft and golden, accentuating the reddish-brown tones of the henna paste against the skin." src="https://lh3.googleusercontent.com/aida-public/AB6AXuBUuMjtq9IJAaEpq-MP5Rrg297WDM1OUwc4U5fpyYOASXLJgoM5SY-cIAH85ZNoInpnzBxTxh5pL3aUq8skWD4V5FOf4dmPmblGMSxhHPAs8_UXKsmkN4jXaebXv4Z3MQXcOkVil6OOBdiOW5yVD6hSk8we3XeuOqzWqjyELa3iXle0Vh7P58tHaBVGjcjS25kARVyWHZIVEjMrvn_dVerGmGlrzUU1EZP3f_-nu-Yj0SoE1rfXtzvSfAjh_h-Jkzq8RAvAdQti-XA"/>
</div>
<div class="flex-1">
<div class="flex justify-between items-start">
<h2 class="font-title-md text-title-md text-on-surface">Classic Henna Design</h2>
<span class="font-title-md text-title-md text-berry-red">₹100</span>
</div>
<p class="font-body-sm text-body-sm text-on-surface-variant">by fdsf</p>
<div class="mt-stack-sm flex gap-stack-sm"><button class="text-berry-red font-label-md text-label-md underline hover:opacity-70 transition-opacity">View Design</button><span class="text-on-surface-variant/30">|</span><button class="text-berry-red font-label-md text-label-md underline hover:opacity-70 transition-opacity">View Artist Profile</button></div>
</div>
</section><section class="bg-surface-container-lowest rounded-xl p-stack-md flex gap-stack-md items-center shadow-sm border border-muted-border/20">
<div class="w-20 h-20 rounded-lg overflow-hidden shrink-0 bg-surface-container rounded-xl">
<img alt="Mandala Sole Henna" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida/AP1WRLt69_oJQX8DnWTXZVDSMXm6AXH9GwAu6zzxAvrh-un9aAzyQMtfbnN_DE6lNkPY0VpHj1S-fWUu0clvGssDB-lphrFWpZ3PODP4lGvyHi9mhEUd2dYofEdrKzqHIWqXMdikYCErI1TMtK1T_l0s6JAQXM4v03w9ZbyDMQGLuHppNYAw6m7DgoJ3Fk3DgQLHTf0NgPkO8VYw6OYjEnSP8k5e1ZJ28YxfrGFS_P9yBDEvdukB5Dz89wlQ1Q"/>
</div>
<div class="flex-1">
<div class="flex justify-between items-start">
<h2 class="font-title-md text-title-md text-on-surface">Mandala Sole Henna</h2>
<span class="font-title-md text-title-md text-berry-red">₹500</span>
</div>
<p class="font-body-sm text-body-sm text-on-surface-variant">by fdsf</p>
<div class="mt-stack-sm flex gap-stack-sm">
<button class="text-berry-red font-label-md text-label-md underline hover:opacity-70 transition-opacity">View Design</button>
<span class="text-on-surface-variant/30">|</span>
<button class="text-berry-red font-label-md text-label-md underline hover:opacity-70 transition-opacity">View Artist Profile</button>
</div>
</div>
</section>
<!-- Progress Indicator -->
<div class="flex justify-center items-center gap-stack-md">
<div class="flex flex-col items-center gap-1">
<div class="w-8 h-8 rounded-full bg-berry-red text-white flex items-center justify-center">
<span class="material-symbols-outlined text-[18px]" style="font-variation-settings: 'FILL' 1;">check</span>
</div>
<span class="font-label-sm text-label-sm text-berry-red">Date/Time</span>
</div>
<div class="w-12 h-[1px] bg-berry-red/30 mb-5"></div>
<div class="flex flex-col items-center gap-1">
<div class="w-8 h-8 rounded-full bg-berry-red text-white flex items-center justify-center font-label-md text-label-md">2</div>
<span class="font-label-sm text-label-sm text-berry-red">Details</span>
</div>
<div class="w-12 h-[1px] bg-muted-border mb-5"></div>
<div class="flex flex-col items-center gap-1">
<div class="w-8 h-8 rounded-full bg-surface-variant text-on-surface-variant flex items-center justify-center font-label-md text-label-md border border-muted-border">3</div>
<span class="font-label-sm text-label-sm text-on-surface-variant">Confirm</span>
</div>
</div>
<!-- Booking Form Section -->
<section class="flex flex-col gap-stack-md">
<h3 class="font-headline-lg-mobile text-headline-lg-mobile text-on-background">Tell us about yourself</h3>
<div class="flex flex-col gap-stack-md">
<!-- Full Name Field -->
<div class="flex flex-col gap-1">
<div class="relative group">
<input class="w-full bg-transparent border-2 border-berry-red rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:ring-0 focus:outline-none transition-colors" id="fullname" placeholder="Full Name" type="text" value="John Doe"/>
<label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-berry-red" for="fullname">Full Name</label>
</div>
<p class="font-label-sm text-label-sm text-error ml-2">Name must be at least 2 characters</p>
</div>
<!-- Phone Number Field -->
<div class="flex flex-col gap-1">
<div class="relative group">
<input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="phone" placeholder="Phone Number" type="tel"/>
</div>
<p class="font-label-sm text-label-sm text-on-surface-variant ml-2">Phone number must be exactly 10 digits</p>
</div>
<!-- Email Field -->
<div class="relative group">
<input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="email" placeholder="Email (optional)" type="email"/>
</div>
<!-- Service Address Field -->
<div class="flex flex-col gap-1">
<div class="relative group">
<textarea class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors resize-none" id="address" placeholder="Service Address" rows="3"></textarea>
</div>
<p class="font-label-sm text-label-sm text-on-surface-variant ml-2">Address must be at least 5 characters</p>
</div>
</div>
</section>
<!-- Bottom Action Bar (Fixed but within container) -->
<div class="flex gap-stack-md pt-stack-md">
<button class="flex-1 py-4 border-2 border-secondary text-secondary rounded-xl font-title-md text-title-md hover:bg-secondary/5 transition-all active:scale-[0.98]">
        Back
      </button>
<button class="flex-1 py-4 bg-berry-red text-on-primary rounded-xl font-title-md text-title-md shadow-lg shadow-berry-red/20 hover:opacity-90 transition-all active:scale-[0.98]">
        Next
      </button>
</div>
</main>
<!-- BottomNavBar (Icons Only) -->
<nav class="fixed bottom-0 w-full z-50 pb-safe pointer-events-none">
<div class="flex justify-around items-center px-margin-mobile py-stack-md w-full max-w-md mx-auto mb-4 rounded-full bg-warm-rose/90 dark:bg-surface-container/90 backdrop-blur-lg shadow-[0_-4px_20px_rgba(34,25,25,0.08)] pointer-events-auto">
<div class="flex items-center justify-center text-secondary w-12 h-12 hover:bg-blush-surface dark:hover:bg-surface-container-high rounded-full transition-all duration-300 active:scale-90 cursor-pointer">
<span class="material-symbols-outlined" data-icon="home">home</span>
</div>
<div class="flex items-center justify-center text-secondary w-12 h-12 hover:bg-blush-surface dark:hover:bg-surface-container-high rounded-full transition-all duration-300 active:scale-90 cursor-pointer">
<span class="material-symbols-outlined" data-icon="calendar_month">calendar_month</span>
</div>
<div class="flex items-center justify-center bg-primary text-on-primary rounded-full w-12 h-12 shadow-md scale-110 active:scale-90 transition-all duration-300 ease-in-out cursor-pointer">
<span class="material-symbols-outlined" data-icon="pentagon" style="font-variation-settings: 'FILL' 1;">pentagon</span>
</div>
<div class="flex items-center justify-center text-secondary w-12 h-12 hover:bg-blush-surface dark:hover:bg-surface-container-high rounded-full transition-all duration-300 active:scale-90 cursor-pointer">
<span class="material-symbols-outlined" data-icon="favorite">favorite</span>
</div>
<div class="flex items-center justify-center text-secondary w-12 h-12 hover:bg-blush-surface dark:hover:bg-surface-container-high rounded-full transition-all duration-300 active:scale-90 cursor-pointer">
<span class="material-symbols-outlined" data-icon="person">person</span>
</div>
</div>
</nav>
<script>
    // Micro-interactions for form fields
    const inputs = document.querySelectorAll('input, textarea');
    inputs.forEach(input => {
      input.addEventListener('focus', () => {
        const label = input.parentElement.querySelector('label');
        if (label) {
          label.classList.add('text-berry-red');
          label.classList.remove('text-on-surface-variant');
        }
      });
      input.addEventListener('blur', () => {
        const label = input.parentElement.querySelector('label');
        if (label && !input.value) {
          // Keep red if there's an error state
        } else if (label) {
          label.classList.remove('text-berry-red');
          label.classList.add('text-on-surface-variant');
        }
      });
    });

    // Simple scroll effect for top bar
    window.addEventListener('scroll', () => {
      const header = document.querySelector('header');
      if (window.scrollY > 10) {
        header.classList.add('shadow-sm');
      } else {
        header.classList.remove('shadow-sm');
      }
    });
  </script>
</body></html>

Step 3 — 

<!DOCTYPE html>

<html class="light" lang="en" style=""><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>Confirm Booking - Occasi</title>
<!-- Tailwind CSS -->
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<!-- Material Symbols -->
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<!-- Google Fonts: Manrope -->
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        .step-completed {
            font-variation-settings: 'FILL' 1;
        }
        /* Custom scrollbar for better aesthetics */
        ::-webkit-scrollbar {
            width: 4px;
        }
        ::-webkit-scrollbar-track {
            background: transparent;
        }
        ::-webkit-scrollbar-thumb {
            background: #857373;
            border-radius: 10px;
        }
    </style>
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "on-error-container": "#93000a",
                        "surface-container-low": "#fff0f0",
                        "surface-tint": "#a53841",
                        "on-primary-accent": "#D06D60",
                        "tertiary-fixed-dim": "#e5c18d",
                        "muted-border": "#857373",
                        "inverse-on-surface": "#ffedec",
                        "error": "#ba1a1a",
                        "on-secondary": "#ffffff",
                        "surface-dim": "#e7d6d5",
                        "on-tertiary": "#ffffff",
                        "primary": "#761522",
                        "on-background": "#221919",
                        "inverse-surface": "#382e2e",
                        "tertiary-container": "#694f25",
                        "blush-surface": "#F4DDDD",
                        "on-tertiary-container": "#e6c28e",
                        "background": "#fff8f7",
                        "tertiary": "#4f3810",
                        "primary-container": "#962d37",
                        "secondary-container": "#fed2d2",
                        "surface": "#fff8f7",
                        "on-error": "#ffffff",
                        "on-primary-fixed": "#40000a",
                        "outline": "#8a7171",
                        "on-secondary-fixed-variant": "#5d3f3f",
                        "on-primary-fixed-variant": "#85202c",
                        "tertiary-fixed": "#ffddae",
                        "outline-variant": "#ddc0bf",
                        "surface-container-lowest": "#ffffff",
                        "on-secondary-container": "#7a5858",
                        "on-primary-container": "#ffb4b5",
                        "surface-bright": "#fff8f7",
                        "warm-rose": "#FFF8F7",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "on-secondary-fixed": "#2c1515",
                        "inverse-primary": "#ffb3b4",
                        "surface-variant": "#f0dede",
                        "primary-fixed": "#ffdad9",
                        "on-surface-variant": "#574242",
                        "surface-container": "#fceae9",
                        "secondary-fixed-dim": "#e7bcbc",
                        "primary-fixed-dim": "#ffb3b4",
                        "error-red": "#BA1A1A",
                        "berry-red": "#962D37",
                        "surface-container-high": "#f6e4e3",
                        "secondary": "#775656",
                        "gold-accent": "#FFFFDDAF",
                        "on-surface": "#221919",
                        "surface-container-highest": "#f0dede",
                        "secondary-fixed": "#ffdad9",
                        "on-tertiary-fixed": "#281800",
                        "on-primary": "#ffffff",
                        "error-container": "#ffdad6"
                    },
                    "borderRadius": {
                        "DEFAULT": "0.25rem",
                        "lg": "0.5rem",
                        "xl": "0.75rem",
                        "full": "9999px"
                    },
                    "spacing": {
                        "stack-lg": "2rem",
                        "margin-desktop": "2.5rem",
                        "gutter": "1rem",
                        "stack-sm": "0.5rem",
                        "stack-md": "1rem",
                        "margin-mobile": "1rem"
                    },
                    "fontFamily": {
                        "title-md": ["manrope"],
                        "label-sm": ["manrope"],
                        "headline-lg": ["manrope"],
                        "label-md": ["manrope"],
                        "body-sm": ["manrope"],
                        "display-lg": ["manrope"],
                        "title-lg": ["manrope"],
                        "headline-lg-mobile": ["manrope"],
                        "body-md": ["manrope"]
                    },
                    "fontSize": {
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
                        "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
                        "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
                        "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                        "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}]
                    }
                },
            },
        }
    </script>
</head>
<body class="bg-background font-body-md text-on-background min-h-screen pb-32">
<!-- TopAppBar -->
<header class="fixed top-0 w-full z-50 bg-warm-rose/80 backdrop-blur-md flex items-center justify-between px-margin-mobile h-16">
<div class="flex items-center gap-stack-md">
<button class="hover:opacity-80 transition-opacity scale-95 duration-200 transition-transform">
<span class="material-symbols-outlined text-primary">arrow_back</span>
</button>
<h1 class="font-title-lg text-title-lg text-primary">Confirm Booking</h1>
</div>
<div class="text-on-surface-variant font-label-md text-label-md">
            Step 3 of 3
        </div>
</header>
<main class="pt-24 px-margin-mobile max-w-md mx-auto space-y-stack-lg">
<!-- Stepper Component -->
<div class="flex justify-center items-center gap-stack-md">
<div class="flex flex-col items-center gap-1">
<div class="w-8 h-8 rounded-full bg-berry-red text-white flex items-center justify-center">
<span class="material-symbols-outlined text-[18px]" style="font-variation-settings: 'FILL' 1;">check</span>
</div>
<span class="font-label-sm text-label-sm text-berry-red">Date/Time</span>
</div>
<div class="w-12 h-[1px] bg-berry-red/30 mb-5"></div>
<div class="flex flex-col items-center gap-1">
<div class="w-8 h-8 rounded-full bg-berry-red text-white flex items-center justify-center">
<span class="material-symbols-outlined text-[18px]" style="font-variation-settings: 'FILL' 1;">check</span>
</div>
<span class="font-label-sm text-label-sm text-berry-red">Details</span>
</div>
<div class="w-12 h-[1px] bg-berry-red/30 mb-5"></div>
<div class="flex flex-col items-center gap-1">
<div class="w-8 h-8 rounded-full bg-berry-red text-white flex items-center justify-center font-label-md text-label-md">3</div>
<span class="font-label-sm text-label-sm text-berry-red">Confirm</span>
</div>
</div>
<!-- Booking Summary Card -->
<section class="bg-white rounded-xl overflow-hidden shadow-[0_-4px_20px_rgba(34,25,25,0.04)]">
<div class="p-stack-md border-b border-outline-variant/30">
<h2 class="font-title-md text-title-md text-on-surface">Booking Summary</h2>
</div>
<div class="p-stack-md space-y-4"><div class="flex justify-between items-center"><span class="text-on-surface-variant font-body-sm text-body-sm">Date</span><span class="text-on-surface font-title-md text-title-md">2026-06-08</span></div><div class="flex justify-between items-center"><span class="text-on-surface-variant font-body-sm text-body-sm">Time</span><span class="text-on-surface font-title-md text-title-md">03:00</span></div><hr class="border-outline-variant/30"/><div class="grid grid-cols-1 gap-2"><div class="flex justify-between"><span class="text-on-surface-variant font-body-sm text-body-sm">Name</span><span class="text-on-surface font-title-md text-title-md">fsdfd</span></div><div class="flex justify-between"><span class="text-on-surface-variant font-body-sm text-body-sm">Phone</span><span class="text-on-surface font-title-md text-title-md">1234567890</span></div><div class="flex justify-between"><span class="text-on-surface-variant font-body-sm text-body-sm">Address</span><span class="text-on-surface font-title-md text-title-md">Mumbai</span></div></div><hr class="border-outline-variant/30"/><div class="space-y-4"><div class="flex gap-4 items-start"><img alt="Mehndi Design" class="w-20 h-20 rounded-lg object-cover shadow-sm" src="https://lh3.googleusercontent.com/aida-public/AB6AXuDGWo0HaO7bNQSMQWSNQ4bXCwqcOv6QIDBnLPizgwup4ZTBWTqt7kv_YfvIWdrMMrw5XAu_oAfMFaM_MK5vAlmp2rc4HCCmmqNtJNVJnuJ7_1f6JHDAW4OTLJaF5Iex5tx3YcVDUkZTs1CvrzAEZH7Su5zp_P9xvMC5kEnMlE6iuLwdYrtKc8IQmk5RmwyXye901D4Vp-VjTtXzdWS_pSFdKFnWlh1avqo2hRmHy8uwz1mYlq_RY_G5mfeF3-xqlocnx595tlo2Lys"/><div class="flex-1 space-y-1"><div class="flex justify-between"><span class="text-on-surface font-title-md text-title-md">Classic Henna Design (Hand)</span><span class="text-primary font-bold">₹100</span></div><div class="flex justify-between items-center"><span class="text-on-surface-variant text-label-sm font-label-sm">Artist: fdsf</span><span class="px-2 py-0.5 rounded-full bg-secondary-container text-on-secondary-container text-[10px] font-bold uppercase tracking-wider">Simple</span></div><div class="flex gap-4 pt-1"><button class="text-primary text-label-sm font-label-md hover:underline">View Design</button><button class="text-primary text-label-sm font-label-md hover:underline">View Artist Profile</button></div></div></div><div class="flex gap-4 items-start pt-2 border-t border-outline-variant/30"><div class="w-20 h-20 rounded-lg overflow-hidden shadow-sm">https://lh3.googleusercontent.com/aida/AP1WRLt69_oJQX8DnWTXZVDSMXm6AXH9GwAu6zzxAvrh-un9aAzyQMtfbnN_DE6lNkPY0VpHj1S-fWUu0clvGssDB-lphrFWpZ3PODP4lGvyHi9mhEUd2dYofEdrKzqHIWqXMdikYCErI1TMtK1T_l0s6JAQXM4v03w9ZbyDMQGLuHppNYAw6m7DgoJ3Fk3DgQLHTf0NgPkO8VYw6OYjEnSP8k5e1ZJ28YxfrGFS_P9yBDEvdukB5Dz89wlQ1Q</div><div class="flex-1 space-y-1"><div class="flex justify-between"><span class="text-on-surface font-title-md text-title-md">Mandala Sole Henna (Feet)</span><span class="text-primary font-bold">₹500</span></div><div class="flex justify-between items-center"><span class="text-on-surface-variant text-label-sm font-label-sm">Artist: fdsf</span><span class="px-2 py-0.5 rounded-full bg-secondary-container text-on-secondary-container text-[10px] font-bold uppercase tracking-wider">Mid</span></div><div class="flex gap-4 pt-1"><button class="text-primary text-label-sm font-label-md hover:underline">View Design</button><button class="text-primary text-label-sm font-label-md hover:underline">View Artist Profile</button></div></div></div></div></div>
</section>
<!-- Payment Method Section -->
<section class="space-y-stack-md">
<h3 class="font-title-lg text-title-lg text-on-surface px-1">Payment Method</h3>
<div class="space-y-stack-sm">
<!-- Option 1: Selected -->
<div class="p-stack-md rounded-xl bg-white border-2 border-berry-red shadow-sm flex items-center justify-between cursor-pointer group transition-all" onclick="selectPayment(this)">
<div class="flex items-center gap-stack-md">
<div class="w-10 h-10 rounded-full bg-surface-container flex items-center justify-center text-primary">
<span class="material-symbols-outlined">payments</span>
</div>
<div>
<p class="font-title-md text-title-md text-on-surface">Pay Online</p>
<p class="font-label-sm text-label-sm text-on-surface-variant">Pay securely via Razorpay</p>
</div>
</div>
<div class="payment-check text-berry-red">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">check_circle</span>
</div>
</div>
<!-- Option 2 -->
<div class="p-stack-md rounded-xl bg-white border-2 border-transparent hover:border-outline-variant shadow-sm flex items-center justify-between cursor-pointer group transition-all" onclick="selectPayment(this)">
<div class="flex items-center gap-stack-md">
<div class="w-10 h-10 rounded-full bg-surface-container flex items-center justify-center text-secondary">
<span class="material-symbols-outlined">handshake</span>
</div>
<div>
<p class="font-title-md text-title-md text-on-surface">Pay After Service</p>
<p class="font-label-sm text-label-sm text-on-surface-variant">Pay the artist after the session</p>
</div>
</div>
<div class="payment-check text-outline-variant group-hover:text-outline hidden">
<span class="material-symbols-outlined">check_circle</span>
</div>
</div>
</div>
</section>
<!-- Action Buttons -->
<div class="flex gap-4 pt-4">
<button class="flex-1 py-4 px-6 rounded-xl border border-secondary text-secondary font-title-md text-title-md hover:bg-surface-variant transition-colors active:scale-95 duration-200">
                Back
            </button>
<button class="flex-[2] py-4 px-6 rounded-xl bg-berry-red text-white font-title-md text-title-md shadow-md hover:opacity-90 transition-all active:scale-95 duration-200 flex items-center justify-center gap-2">
<span class="">Confirm Booking</span>
<span class="material-symbols-outlined text-[20px]">arrow_forward</span>
</button>
</div>
</main>
<!-- BottomNavBar -->
<nav class="fixed bottom-0 w-full z-50 pb-safe">
<div class="flex justify-around items-center px-margin-mobile py-stack-md w-full max-w-md mx-auto mb-4 rounded-full bg-warm-rose/90 backdrop-blur-lg shadow-[0_-4px_20px_rgba(34,25,25,0.08)]">
<a class="flex items-center justify-center text-secondary w-12 h-12 hover:bg-blush-surface rounded-full transition-colors scale-110 active:scale-90 duration-300" href="#">
<span class="material-symbols-outlined">home</span>
</a>
<!-- Calendar active based on "booking" context -->
<a class="flex items-center justify-center bg-primary text-on-primary rounded-full w-12 h-12 shadow-md scale-110 active:scale-90 duration-300" href="#">
<span class="material-symbols-outlined" style="font-variation-settings: 'FILL' 1;">calendar_month</span>
</a>
<a class="flex items-center justify-center text-secondary w-12 h-12 hover:bg-blush-surface rounded-full transition-colors scale-110 active:scale-90 duration-300" href="#">
<span class="material-symbols-outlined">pentagon</span>
</a>
<a class="flex items-center justify-center text-secondary w-12 h-12 hover:bg-blush-surface rounded-full transition-colors scale-110 active:scale-90 duration-300" href="#">
<span class="material-symbols-outlined">favorite</span>
</a>
<a class="flex items-center justify-center text-secondary w-12 h-12 hover:bg-blush-surface rounded-full transition-colors scale-110 active:scale-90 duration-300" href="#">
<span class="material-symbols-outlined">person</span>
</a>
</div>
</nav>
<script>
        function selectPayment(element) {
            // Remove selection from all payment options
            document.querySelectorAll('section div.rounded-xl').forEach(opt => {
                opt.classList.remove('border-berry-red');
                opt.classList.add('border-transparent');
                const check = opt.querySelector('.payment-check');
                if(check) {
                    check.classList.add('hidden');
                }
            });

            // Add selection to clicked option
            element.classList.remove('border-transparent', 'hover:border-outline-variant');
            element.classList.add('border-berry-red');
            const check = element.querySelector('.payment-check');
            if(check) {
                check.classList.remove('hidden');
                check.classList.add('text-berry-red');
                check.querySelector('span').style.fontVariationSettings = "'FILL' 1";
            }
        }
    </script>
</body></html>
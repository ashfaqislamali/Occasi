<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>Artist Onboarding - Step 1</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
    tailwind.config = {
      darkMode: "class",
      theme: {
        extend: {
          "colors": {
            "secondary-container": "#fed2d2",
            "on-surface": "#221919",
            "error": "#ba1a1a",
            "surface-variant": "#f0dede",
            "outline": "#8a7171",
            "inverse-on-surface": "#ffedec",
            "surface-container": "#fceae9",
            "on-tertiary-fixed": "#281800",
            "gold-accent": "#FFFFDDAF",
            "secondary-fixed": "#ffdad9",
            "primary": "#761522",
            "on-primary-fixed": "#40000a",
            "surface-bright": "#fff8f7",
            "on-secondary-fixed": "#2c1515",
            "secondary-fixed-dim": "#e7bcbc",
            "outline-variant": "#ddc0bf",
            "background": "#fff8f7",
            "tertiary": "#4f3810",
            "tertiary-container": "#694f25",
            "on-primary": "#ffffff",
            "on-background": "#221919",
            "primary-fixed-dim": "#ffb3b4",
            "on-primary-accent": "#D06D60",
            "on-tertiary-fixed-variant": "#5b421a",
            "on-error-container": "#93000a",
            "on-tertiary": "#ffffff",
            "surface-tint": "#a53841",
            "on-secondary-container": "#7a5858",
            "inverse-surface": "#382e2e",
            "surface": "#fff8f7",
            "on-primary-container": "#ffb4b5",
            "on-primary-fixed-variant": "#85202c",
            "surface-container-lowest": "#ffffff",
            "surface-container-low": "#fff0f0",
            "error-container": "#ffdad6",
            "primary-fixed": "#ffdad9",
            "on-secondary": "#ffffff",
            "tertiary-fixed-dim": "#e5c18d",
            "on-surface-variant": "#574242",
            "surface-dim": "#e7d6d5",
            "surface-container-highest": "#f0dede",
            "warm-rose": "#FFF8F7",
            "surface-container-high": "#f6e4e3",
            "on-tertiary-container": "#e6c28e",
            "on-error": "#ffffff",
            "blush-surface": "#F4DDDD",
            "inverse-primary": "#ffb3b4",
            "secondary": "#775656",
            "muted-border": "#857373",
            "on-secondary-fixed-variant": "#5d3f3f",
            "error-red": "#BA1A1A",
            "primary-container": "#962d37",
            "tertiary-fixed": "#ffddae",
            "berry-red": "#962D37"
          },
          "borderRadius": {
            "DEFAULT": "0.25rem",
            "lg": "0.5rem",
            "xl": "0.75rem",
            "full": "9999px"
          },
          "spacing": {
            "stack-md": "1rem",
            "stack-lg": "2rem",
            "stack-sm": "0.5rem",
            "margin-desktop": "2.5rem",
            "gutter": "1rem",
            "margin-mobile": "1rem"
          },
          "fontFamily": {
            "headline-lg": ["manrope"],
            "body-sm": ["manrope"],
            "display-lg": ["manrope"],
            "body-md": ["manrope"],
            "label-sm": ["manrope"],
            "headline-lg-mobile": ["manrope"],
            "title-lg": ["manrope"],
            "label-md": ["manrope"],
            "title-md": ["manrope"]
          },
          "fontSize": {
            "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
            "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
            "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
            "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
            "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
            "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
            "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
            "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
            "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}]
          }
        },
      },
    }
  </script>
<style>
    body {
      background-color: #FFF8F7;
      color: #221919;
      font-family: 'Manrope', sans-serif;
      -webkit-tap-highlight-color: transparent;
    }
    .material-symbols-outlined {
      font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
    }
    .active-step {
      background-color: #962D37;
      color: #ffffff;
    }
    .inactive-step {
      background-color: transparent;
      color: #8a7171;
      border: 1px solid #8a7171;
    }
    .step-line {
      height: 1px;
      flex-grow: 1;
      background-color: #ddc0bf;
    }
    .scroll-hide::-webkit-scrollbar {
      display: none;
    }
  </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
</head>
<body class="bg-warm-rose min-h-screen flex flex-col">
<!-- Top Navigation Shell -->
<header class="bg-primary pt-12 pb-8 px-margin-mobile flex flex-col gap-2 sticky top-0 z-40 shadow-md">
<div class="flex items-center justify-between">
<button aria-label="Go back" class="text-on-primary active:scale-95 transition-transform">
<span class="material-symbols-outlined">arrow_back</span>
</button>
<h1 class="font-headline-lg-mobile text-headline-lg-mobile text-on-primary">Artist Onboarding</h1>
<button aria-label="Help" class="text-on-primary active:scale-95 transition-transform">
<span class="material-symbols-outlined">help_outline</span>
</button>
</div>
<div class="mt-2 text-on-primary/80 font-body-md text-body-md">
      Fill in your details to get started
    </div>
</header>
<!-- Content Canvas -->
<main class="flex-1 px-margin-mobile pt-8 pb-32">
<!-- Step Tracker -->
<div class="flex justify-center items-center gap-2 max-w-xs mx-auto mb-stack-lg">
<div class="flex flex-col items-center gap-1.5">
<div class="w-8 h-8 rounded-full bg-berry-red text-on-primary flex items-center justify-center font-label-md text-label-md">
1
</div>
<span class="font-label-sm text-[10px] text-berry-red font-medium">Details</span>
</div>
<div class="w-12 h-[1px] bg-outline-variant/50 -mt-5"></div>
<div class="flex flex-col items-center gap-1.5">
<div class="w-8 h-8 rounded-full border border-outline text-on-surface-variant flex items-center justify-center font-label-md text-label-md">2</div>
<span class="font-label-sm text-[10px] text-on-surface-variant font-medium">Portfolio</span>
</div>
<div class="w-12 h-[1px] bg-outline-variant/50 -mt-5"></div>
<div class="flex flex-col items-center gap-1.5">
<div class="w-8 h-8 rounded-full border border-outline text-on-surface-variant flex items-center justify-center font-label-md text-label-md">3</div>
<span class="font-label-sm text-[10px] text-on-surface-variant font-medium">Verify</span>
</div>
</div>
<form class="flex flex-col gap-stack-md max-w-md mx-auto">
<!-- Section: Personal Info -->
<div class="flex flex-col gap-stack-md">
<!-- Full Name Field -->
<div class="flex flex-col gap-1">
<div class="relative group">
<input class="w-full bg-transparent border-2 border-berry-red rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:ring-0 focus:outline-none transition-colors" id="fullname" placeholder="Full Name" type="text" value="Ananya Sharma"/>
<label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-berry-red" for="fullname">Full Name *</label>
</div>
<p class="font-label-sm text-label-sm text-error ml-2">Name must be at least 2 characters</p>
</div>
<!-- Email Field -->
<div class="flex flex-col gap-1">
<div class="relative group">
<input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="email" placeholder="Email Address" type="email"/>
<label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-on-surface-variant" for="email">Email Address *</label>
</div>
<p class="font-label-sm text-label-sm text-on-surface-variant ml-2">Please enter a valid email address</p>
</div>
<!-- Phone Number Field -->
<div class="flex flex-col gap-1">
<div class="relative group">
<div class="flex items-center border border-muted-border rounded-xl focus-within:border-berry-red transition-colors">
<span class="pl-4 text-on-surface-variant font-body-md">+91</span>
<input class="w-full bg-transparent border-none px-2 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:ring-0 focus:outline-none" id="phone" placeholder="00000 00000" type="tel"/>
</div>
<label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-on-surface-variant" for="phone">Phone Number *</label>
</div>
<p class="font-label-sm text-label-sm text-on-surface-variant ml-2">Phone number must be exactly 10 digits</p>
</div>
<!-- City Field -->
<div class="relative group">
<input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="city" placeholder="Select your city" type="text"/>
<label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-on-surface-variant" for="city">City *</label>
</div>
<!-- Password Fields -->
<div class="mt-stack-lg border-t border-outline-variant pt-stack-lg">
<h2 class="font-title-lg text-title-lg text-on-surface">Set a password for your account</h2>
<p class="font-body-sm text-body-sm text-on-surface-variant mb-4">Secure your artist profile</p>
<div class="grid grid-cols-1 gap-stack-md">
<div class="relative group">
<input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="password" placeholder="Password" type="password"/>
<label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-on-surface-variant" for="password">Password *</label>
</div>
<div class="relative group">
<input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="confirm-password" placeholder="Confirm Password" type="password"/>
<label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-on-surface-variant" for="confirm-password">Confirm Password *</label>
</div>
</div>
</div>
</div>
<!-- Section: Pricing -->
<div class="mt-stack-lg border-t border-outline-variant pt-stack-lg"><h2 class="font-title-lg text-title-lg text-on-surface">Pricing Tiers (₹)</h2><p class="font-body-sm text-body-sm text-on-surface-variant mb-4">Set your rate for each complexity level</p><div class="space-y-8"><div class="flex flex-col gap-4"><h3 class="font-title-md text-title-md text-berry-red flex items-center gap-2"><span class="material-symbols-outlined">front_hand</span>Hand Designs</h3><div class="grid grid-cols-2 gap-stack-md"><div class="relative group"><input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="price-hand-simple" placeholder="500" type="number"/><label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-on-surface-variant" for="price-hand-simple">Simple (₹)</label></div><div class="relative group"><input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="price-hand-mid" placeholder="1200" type="number"/><label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-on-surface-variant" for="price-hand-mid">Mid (₹)</label></div><div class="relative group"><input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="price-hand-complex" placeholder="2500" type="number"/><label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-on-surface-variant" for="price-hand-complex">Complex (₹)</label></div><div class="relative group"><input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="price-hand-bridal" placeholder="5000" type="number"/><label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-on-surface-variant" for="price-hand-bridal">Bridal (₹)</label></div></div></div><div class="flex flex-col gap-4"><h3 class="font-title-md text-title-md text-berry-red flex items-center gap-2"><span class="material-symbols-outlined">footprint</span>Feet Designs</h3><div class="grid grid-cols-2 gap-stack-md"><div class="relative group"><input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="price-feet-simple" placeholder="500" type="number"/><label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-on-surface-variant" for="price-feet-simple">Simple (₹)</label></div><div class="relative group"><input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="price-feet-mid" placeholder="1200" type="number"/><label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-on-surface-variant" for="price-feet-mid">Mid (₹)</label></div><div class="relative group"><input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="price-feet-complex" placeholder="2500" type="number"/><label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-on-surface-variant" for="price-feet-complex">Complex (₹)</label></div><div class="relative group"><input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="price-feet-bridal" placeholder="5000" type="number"/><label class="absolute -top-2.5 left-3 bg-background px-1 font-label-sm text-label-sm text-on-surface-variant" for="price-feet-bridal">Bridal (₹)</label></div></div></div></div></div>
</form>
<!-- Decorative Element -->
<div class="mt-12 flex justify-center opacity-10">
<div class="w-32 h-32 rounded-full border-4 border-primary/20 flex items-center justify-center">
<span class="material-symbols-outlined text-6xl text-primary">palette</span>
</div>
</div>
</main>
<!-- Bottom Action Shell -->
<footer class="fixed bottom-0 left-0 w-full bg-surface-bright/80 backdrop-blur-md px-margin-mobile py-6 z-50">
<div class="max-w-md mx-auto">
<button class="w-full bg-berry-red text-on-primary py-4 rounded-xl font-title-md text-title-md shadow-lg active:scale-95 transition-all duration-150 flex items-center justify-center gap-2">
        Next
        <span class="material-symbols-outlined text-lg">chevron_right</span>
</button>
<div class="w-32 h-1.5 bg-on-surface/10 rounded-full mx-auto mt-6"></div>
</div>
</footer>
<!-- Visual Polish Scripts -->
<script>
    // Micro-interaction for inputs
    const inputs = document.querySelectorAll('input');
    inputs.forEach(input => {
      input.addEventListener('focus', () => {
        input.parentElement.classList.add('scale-[1.01]');
        input.parentElement.classList.add('transition-transform');
      });
      input.addEventListener('blur', () => {
        input.parentElement.classList.remove('scale-[1.01]');
      });
    });

    // Simple Form Validation Visual Feedback
    const submitBtn = document.querySelector('button.bg-berry-red');
    submitBtn.addEventListener('click', (e) => {
      // Logic for step transition could go here
      console.log('Navigating to step 2...');
    });
  </script>
</body></html>
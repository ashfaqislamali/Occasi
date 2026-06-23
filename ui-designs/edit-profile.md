<!DOCTYPE html><html class="light" lang="en" style=""><head>
<meta charset="utf-8">
<meta content="width=device-width, initial-scale=1.0" name="viewport">
<title>Edit Profile - Occasi</title>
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
                        "surface-bright": "#fff8f7",
                        "on-primary-container": "#ffb4b5",
                        "on-secondary-container": "#7a5858",
                        "surface-container-lowest": "#ffffff",
                        "tertiary-fixed": "#ffddae",
                        "outline-variant": "#ddc0bf",
                        "on-primary-fixed-variant": "#85202c",
                        "outline": "#8a7171",
                        "on-secondary-fixed-variant": "#5d3f3f",
                        "on-primary-fixed": "#40000a",
                        "error-container": "#ffdad6",
                        "on-primary": "#ffffff",
                        "on-surface": "#221919",
                        "gold-accent": "#FFFFDDAF",
                        "surface-container-highest": "#f0dede",
                        "secondary-fixed": "#ffdad9",
                        "on-tertiary-fixed": "#281800",
                        "berry-red": "#962D37",
                        "surface-container-high": "#f6e4e3",
                        "secondary": "#775656",
                        "error-red": "#BA1A1A",
                        "secondary-fixed-dim": "#e7bcbc",
                        "primary-fixed-dim": "#ffb3b4",
                        "surface-variant": "#f0dede",
                        "primary-fixed": "#ffdad9",
                        "on-surface-variant": "#574242",
                        "surface-container": "#fceae9",
                        "warm-rose": "#FFF8F7",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "on-secondary-fixed": "#2c1515",
                        "inverse-primary": "#ffb3b4",
                        "primary": "#761522",
                        "on-background": "#221919",
                        "surface-dim": "#e7d6d5",
                        "on-tertiary": "#ffffff",
                        "on-secondary": "#ffffff",
                        "error": "#ba1a1a",
                        "muted-border": "#857373",
                        "inverse-on-surface": "#ffedec",
                        "tertiary-fixed-dim": "#e5c18d",
                        "surface-container-low": "#fff0f0",
                        "surface-tint": "#a53841",
                        "on-primary-accent": "#D06D60",
                        "on-error-container": "#93000a",
                        "on-error": "#ffffff",
                        "surface": "#fff8f7",
                        "primary-container": "#962d37",
                        "secondary-container": "#fed2d2",
                        "on-tertiary-container": "#e6c28e",
                        "tertiary": "#4f3810",
                        "background": "#fff8f7",
                        "blush-surface": "#F4DDDD",
                        "inverse-surface": "#382e2e",
                        "tertiary-container": "#694f25"
                    },
                    "borderRadius": {
                        "DEFAULT": "0.25rem",
                        "lg": "0.5rem",
                        "xl": "0.75rem",
                        "full": "9999px"
                    },
                    "spacing": {
                        "margin-desktop": "2.5rem",
                        "gutter": "1rem",
                        "stack-lg": "2rem",
                        "stack-sm": "0.5rem",
                        "stack-md": "1rem",
                        "margin-mobile": "1rem"
                    },
                    "fontFamily": {
                        "title-lg": ["manrope"],
                        "headline-lg-mobile": ["manrope"],
                        "body-md": ["manrope"],
                        "title-md": ["manrope"],
                        "label-sm": ["manrope"],
                        "headline-lg": ["manrope"],
                        "label-md": ["manrope"],
                        "body-sm": ["manrope"],
                        "display-lg": ["manrope"]
                    },
                    "fontSize": {
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                        "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
                        "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
                        "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
                        "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}]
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
            background-color: #fff8f7;
            -webkit-tap-highlight-color: transparent;
        }
    </style>
</head>
<body class="bg-surface text-on-surface">
<!-- TopAppBar -->
<header class="fixed top-0 w-full z-50 bg-surface/80 dark:bg-surface-dim/80 backdrop-blur-md flex items-center justify-between px-margin-mobile h-16 w-full">
<button class="active:scale-95 transition-transform hover:opacity-80 transition-opacity flex items-center justify-center">
<span class="material-symbols-outlined text-berry-red" style="font-size: 24px;">arrow_back</span>
</button>
<h1 class="font-title-md text-title-md text-berry-red dark:text-primary-fixed-dim flex-1 text-center">Edit Profile</h1>
<button class="active:scale-95 transition-transform hover:opacity-80 transition-opacity flex items-center justify-center">
<span class="material-symbols-outlined text-berry-red" style="font-size: 24px;">more_vert</span>
</button>
</header>
<main class="pt-20 pb-32 px-margin-mobile max-w-lg mx-auto">
<!-- Profile Form Card -->
<div class="bg-surface-container-lowest rounded-xl shadow-[0_4px_20px_rgba(34,25,25,0.04)] p-6 space-y-6">
<!-- Avatar Section (Bonus UX) -->

<!-- Name Field (Error State) -->
<div class="space-y-2">
<label class="block font-label-md text-label-md text-on-surface-variant">Name</label>
<div class="relative">
<input class="w-full h-14 px-4 bg-surface-container-lowest border-2 border-error-red rounded-xl focus:ring-0 focus:border-error-red text-on-surface font-body-md text-body-md placeholder:text-on-surface-variant/40" placeholder="Enter your name" type="text" value="A">
</div>
<p class="text-error-red font-body-sm text-body-sm px-1">Name must be at least 2 characters</p>
</div>
<!-- Mobile Number Field -->
<div class="space-y-2">
<label class="block font-label-md text-label-md text-on-surface-variant">Mobile Number</label>
<div class="relative">
<input class="w-full h-14 px-4 bg-surface-variant border-none rounded-xl text-on-surface-variant font-body-md text-body-md cursor-not-allowed" readonly="" type="tel" value="1234567890">
<span class="absolute right-4 top-1/2 -translate-y-1/2 material-symbols-outlined text-on-surface-variant/60" data-icon="lock">lock</span>
</div>
</div>
<!-- Email Field -->
<div class="space-y-2">
<label class="block font-label-md text-label-md text-on-surface-variant">Email</label>
<div class="relative flex items-center">
<input class="flex-1 w-full h-14 pl-4 pr-20 bg-surface-container-lowest border border-muted-border rounded-xl focus:ring-2 focus:ring-berry-red/20 focus:border-berry-red transition-all text-on-surface font-body-md text-body-md placeholder:text-on-surface-variant/40" placeholder="Enter your email" type="email">
<button class="absolute right-2 h-10 px-4 rounded-lg font-label-md text-label-md transition-all active:scale-95 text-on-surface-variant/40 cursor-not-allowed bg-transparent" disabled="true" onclick="const otp = document.getElementById('otp-section'); otp.classList.remove('max-h-0', 'opacity-0'); otp.classList.add('max-h-96', 'opacity-100', 'mt-6');">
                        Verify
                    </button>
</div>
</div><div class="space-y-4 overflow-hidden transition-all duration-500 max-h-0 opacity-0" id="otp-section">
    <div class="space-y-2">
        <label class="block font-label-md text-label-md text-on-surface-variant">Enter OTP</label>
        <div class="flex gap-3 justify-between">
            <input type="text" maxlength="1" class="w-12 h-14 text-center bg-surface-container-lowest border border-muted-border rounded-xl focus:ring-2 focus:ring-berry-red/20 focus:border-berry-red font-title-md text-title-md text-on-surface">
            <input type="text" maxlength="1" class="w-12 h-14 text-center bg-surface-container-lowest border border-muted-border rounded-xl focus:ring-2 focus:ring-berry-red/20 focus:border-berry-red font-title-md text-title-md text-on-surface">
            <input type="text" maxlength="1" class="w-12 h-14 text-center bg-surface-container-lowest border border-muted-border rounded-xl focus:ring-2 focus:ring-berry-red/20 focus:border-berry-red font-title-md text-title-md text-on-surface">
            <input type="text" maxlength="1" class="w-12 h-14 text-center bg-surface-container-lowest border border-muted-border rounded-xl focus:ring-2 focus:ring-berry-red/20 focus:border-berry-red font-title-md text-title-md text-on-surface">
            <input type="text" maxlength="1" class="w-12 h-14 text-center bg-surface-container-lowest border border-muted-border rounded-xl focus:ring-2 focus:ring-berry-red/20 focus:border-berry-red font-title-md text-title-md text-on-surface">
            <input type="text" maxlength="1" class="w-12 h-14 text-center bg-surface-container-lowest border border-muted-border rounded-xl focus:ring-2 focus:ring-berry-red/20 focus:border-berry-red font-title-md text-title-md text-on-surface">
        </div>
    </div>
    <div class="flex items-center justify-between">
        <button class="font-label-md text-label-md text-berry-red hover:opacity-80 transition-opacity">Resend OTP</button>
        <button class="h-10 px-6 bg-berry-red text-on-primary rounded-lg font-label-md text-label-md shadow-sm active:scale-95 transition-all">Confirm</button>
    </div>
</div>
</div>
<!-- Primary Action Button -->
<div class="mt-8">
<button class="w-full h-14 bg-on-primary-container/40 text-on-primary rounded-xl font-title-md text-title-md shadow-sm transition-all active:scale-[0.98] cursor-default" disabled="">
                Save
            </button>
</div>
</main>
<!-- BottomNavBar -->

<script>
        // Simple input validation simulation
        const nameInput = document.querySelector('input[type="text"]');
        const saveButton = document.querySelector('.mt-8 button');
        
        nameInput.addEventListener('input', (e) => {
            if (e.target.value.length >= 2) {
                e.target.classList.remove('border-error-red');
                e.target.classList.add('border-muted-border');
                e.target.nextElementSibling?.remove(); // Remove error text if existed dynamically
                saveButton.classList.remove('bg-on-primary-container/40', 'cursor-default');
                saveButton.classList.add('bg-berry-red', 'hover:bg-primary-container', 'cursor-pointer');
                saveButton.removeAttribute('disabled');
            } else {
                e.target.classList.add('border-error-red');
                saveButton.classList.add('bg-on-primary-container/40', 'cursor-default');
                saveButton.setAttribute('disabled', 'true');
            }
        });

        // Add active:scale effect to all buttons
        document.querySelectorAll('button').forEach(btn => {
            btn.addEventListener('mousedown', () => btn.classList.add('scale-95'));
            btn.addEventListener('mouseup', () => btn.classList.remove('scale-95'));
            btn.addEventListener('mouseleave', () => btn.classList.remove('scale-95'));
        });
    </script>


<script class="">
(function() {
    const emailInput = document.querySelector('input[type="email"]');
    const verifyBtn = emailInput.nextElementSibling;
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    emailInput.addEventListener('input', (e) => {
        const isValid = emailRegex.test(e.target.value);
        if (isValid) {
            verifyBtn.removeAttribute('disabled');
            verifyBtn.classList.remove('text-on-surface-variant/40', 'cursor-not-allowed', 'bg-surface-variant');
            verifyBtn.classList.add('text-berry-red');
        } else {
            verifyBtn.setAttribute('disabled', 'true');
            verifyBtn.classList.add('text-on-surface-variant/40', 'cursor-not-allowed', 'bg-surface-variant');
            verifyBtn.classList.remove('text-berry-red');
        }
    });
})();
</script></body></html>
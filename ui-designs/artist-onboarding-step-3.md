<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0, viewport-fit=cover" name="viewport"/>
<title>Artist Onboarding - Verify</title>
<!-- Material Symbols for Icons -->
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<!-- Google Fonts: Manrope -->
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet"/>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "primary-fixed": "#ffdad9",
                        "outline-variant": "#ddc0bf",
                        "warm-rose": "#FFF8F7",
                        "on-secondary-container": "#7a5858",
                        "surface-tint": "#a53841",
                        "surface": "#fff8f7",
                        "error-red": "#BA1A1A",
                        "on-surface": "#221919",
                        "inverse-surface": "#382e2e",
                        "secondary-fixed-dim": "#e7bcbc",
                        "primary-container": "#962d37",
                        "on-secondary-fixed": "#2c1515",
                        "secondary-fixed": "#ffdad9",
                        "muted-border": "#857373",
                        "on-primary-fixed": "#40000a",
                        "surface-variant": "#f0dede",
                        "surface-container": "#fceae9",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "inverse-primary": "#ffb3b4",
                        "surface-container-lowest": "#ffffff",
                        "tertiary-container": "#694f25",
                        "surface-container-high": "#f6e4e3",
                        "primary-fixed-dim": "#ffb3b4",
                        "on-primary": "#ffffff",
                        "tertiary-fixed-dim": "#e5c18d",
                        "berry-red": "#962D37",
                        "primary": "#761522",
                        "outline": "#8a7171",
                        "on-secondary-fixed-variant": "#5d3f3f",
                        "on-tertiary-fixed": "#281800",
                        "secondary-container": "#fed2d2",
                        "secondary": "#775656",
                        "on-secondary": "#ffffff",
                        "on-tertiary": "#ffffff",
                        "surface-dim": "#e7d6d5",
                        "background": "#fff8f7",
                        "tertiary": "#4f3810",
                        "surface-bright": "#fff8f7",
                        "surface-container-low": "#fff0f0",
                        "on-error": "#ffffff",
                        "on-tertiary-container": "#e6c28e",
                        "on-primary-fixed-variant": "#85202c",
                        "error-container": "#ffdad6",
                        "on-background": "#221919",
                        "surface-container-highest": "#f0dede",
                        "on-error-container": "#93000a",
                        "on-primary-container": "#ffb4b5",
                        "on-primary-accent": "#D06D60",
                        "gold-accent": "#FFFFDDAF",
                        "tertiary-fixed": "#ffddae",
                        "error": "#ba1a1a",
                        "inverse-on-surface": "#ffedec",
                        "on-surface-variant": "#574242",
                        "blush-surface": "#F4DDDD"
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
                        "margin-mobile": "1rem",
                        "stack-sm": "0.5rem",
                        "margin-desktop": "2.5rem",
                        "gutter": "1rem"
                    },
                    "fontFamily": {
                        "title-md": ["manrope"],
                        "label-sm": ["manrope"],
                        "title-lg": ["manrope"],
                        "display-lg": ["manrope"],
                        "body-md": ["manrope"],
                        "headline-lg-mobile": ["manrope"],
                        "label-md": ["manrope"],
                        "body-sm": ["manrope"],
                        "headline-lg": ["manrope"]
                    },
                    "fontSize": {
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
                        "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
                        "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
                        "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}]
                    }
                },
            },
        }
    </script>
<style>
        body {
            background-color: #FFF8F7;
            -webkit-tap-highlight-color: transparent;
        }
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        /* Custom interaction for inputs */
        input:focus {
            outline: none;
            border-color: #962D37 !important;
            box-shadow: 0 0 0 1px #962D37;
        }
        /* Shake animation for errors */
        @keyframes shake {
            0%, 100% { transform: translateX(0); }
            25% { transform: translateX(-4px); }
            75% { transform: translateX(4px); }
        }
        .animate-shake { animation: shake 0.2s ease-in-out 0s 2; }
    </style>
<style>
        body {
            min-height: max(884px, 100dvh);
        }
    </style>
</head>
<body class="bg-warm-rose font-body-md text-on-surface min-h-screen flex flex-col">
<!-- Top Navigation Shell (Standardized to Step 1) -->
<header class="bg-primary pt-12 pb-8 px-margin-mobile flex flex-col gap-2 sticky top-0 z-40">
<div class="flex items-center justify-between">
<button aria-label="Go back" class="text-on-primary active:scale-95 transition-transform" onclick="window.history.back()">
<span class="material-symbols-outlined">arrow_back</span>
</button>
<h1 class="font-headline-lg-mobile text-headline-lg-mobile text-on-primary">Artist Onboarding</h1>
<button aria-label="Help" class="text-on-primary active:scale-95 transition-transform">
<span class="material-symbols-outlined">help_outline</span>
</button>
</div>
<div class="mt-2 text-on-primary/80 font-body-md text-body-md">
        Verify your details to complete registration
    </div>
</header>
<main class="flex-1 px-margin-mobile pt-8 pb-32 max-w-md mx-auto w-full">
<!-- Step Tracker (Standardized to Step 1 Style, Step 3 Active) -->
<div class="flex justify-center items-center gap-stack-md mb-stack-lg">
<div class="flex flex-col items-center gap-1">
<div class="w-8 h-8 rounded-full bg-berry-red text-white flex items-center justify-center font-label-md text-label-md">
                1
            </div>
<span class="font-label-sm text-label-sm text-berry-red">Details</span>
</div>
<div class="w-12 h-[1px] bg-berry-red/30 mb-5"></div>
<div class="flex flex-col items-center gap-1">
<div class="w-8 h-8 rounded-full bg-berry-red text-white flex items-center justify-center font-label-md text-label-md">
                2
            </div>
<span class="font-label-sm text-label-sm text-berry-red">Portfolio</span>
</div>
<div class="w-12 h-[1px] bg-berry-red/30 mb-5"></div>
<div class="flex flex-col items-center gap-1">
<div class="w-8 h-8 rounded-full bg-berry-red text-white flex items-center justify-center font-label-md text-label-md shadow-[0_4px_10px_rgba(150,45,55,0.2)]">
                3
            </div>
<span class="font-label-sm text-label-sm text-berry-red font-bold">Verify</span>
</div>
</div>
<!-- Verification Sections -->
<div class="flex flex-col gap-stack-md">
<!-- Card 1: Verify Email (Success State) -->
<section class="bg-blush-surface p-5 rounded-xl border border-outline-variant/30 flex items-start gap-4">
<div class="mt-1 flex items-center justify-center text-green-700">
<span class="material-symbols-outlined text-[24px]" style="font-variation-settings: 'FILL' 1;">check_circle</span>
</div>
<div class="flex-1">
<h3 class="font-title-md text-title-md text-on-surface">Verify Email</h3>
<p class="font-body-sm text-body-sm text-on-surface-variant">An OTP has been sent to a@gmail.com</p>
<span class="mt-2 inline-block font-label-md text-label-md text-green-700">Email verified</span>
</div>
</section>
<!-- Card 2: Verify Phone (Active State) -->
<section class="bg-surface-container-lowest p-5 rounded-xl border border-outline-variant shadow-sm">
<div class="mb-6">
<h3 class="font-title-md text-title-md text-on-surface">Verify Phone</h3>
<p class="font-body-sm text-body-sm text-on-surface-variant">We'll send an OTP to 1234567890</p>
</div>
<div class="flex flex-col gap-stack-md">
<!-- Phone OTP Field (Matching established pattern from Step 1) -->
<div class="relative group">
<input class="w-full bg-transparent border border-muted-border rounded-xl px-4 py-3.5 font-body-md text-body-md text-on-surface placeholder:text-on-surface-variant/50 focus:border-berry-red focus:ring-0 focus:outline-none transition-colors" id="phone-otp" maxlength="6" placeholder="Enter 6-digit OTP" type="text"/>
<label class="absolute -top-2.5 left-3 bg-surface-container-lowest px-1 font-label-sm text-label-sm text-on-surface-variant" for="phone-otp">Phone OTP *</label>
</div>
<div class="grid grid-cols-2 gap-4">
<button class="flex items-center justify-center px-4 py-3.5 rounded-xl font-title-md text-title-md bg-surface-variant text-outline transition-all opacity-60 cursor-not-allowed" disabled="" id="resend-btn">
                        Resend in <span class="ml-1" id="timer">57s</span>
</button>
<button class="flex items-center justify-center px-4 py-3.5 rounded-xl font-title-md text-title-md bg-berry-red text-on-primary shadow-md active:scale-95 transition-all hover:bg-primary" id="verify-btn">
                        Verify
                    </button>
</div>
</div>
</section>
</div>
</main>
<!-- Fixed Bottom Action Shell -->
<footer class="fixed bottom-0 left-0 w-full bg-surface-bright/80 backdrop-blur-md px-margin-mobile py-6 z-40 border-t border-outline-variant/10">
<div class="max-w-md mx-auto">
<button class="w-full py-4 border-2 border-berry-red text-berry-red font-title-lg text-title-lg rounded-xl hover:bg-berry-red/5 active:scale-98 transition-all" id="back-btn">
            Back
        </button>
<div class="w-32 h-1.5 bg-on-surface/10 rounded-full mx-auto mt-6"></div>
</div>
</footer>
<script>
    // Timer Logic
    let timeLeft = 57;
    const timerSpan = document.getElementById('timer');
    const resendBtn = document.getElementById('resend-btn');

    const countdown = setInterval(() => {
        if (timeLeft <= 0) {
            clearInterval(countdown);
            resendBtn.innerHTML = "Resend OTP";
            resendBtn.classList.remove('opacity-60', 'cursor-not-allowed');
            resendBtn.classList.add('bg-secondary-container', 'text-on-secondary-container');
            resendBtn.disabled = false;
        } else {
            timeLeft--;
            timerSpan.textContent = `${timeLeft}s`;
        }
    }, 1000);

    // OTP Input logic
    const otpInput = document.getElementById('phone-otp');
    const verifyBtn = document.getElementById('verify-btn');

    otpInput.addEventListener('input', (e) => {
        e.target.value = e.target.value.replace(/[^0-9]/g, '');
        if(e.target.value.length === 6) {
            verifyBtn.classList.add('ring-4', 'ring-primary/20');
        } else {
            verifyBtn.classList.remove('ring-4', 'ring-primary/20');
        }
    });

    // Verification Success micro-interaction
    verifyBtn.addEventListener('click', () => {
        if(otpInput.value.length < 6) {
            otpInput.parentElement.classList.add('animate-shake');
            otpInput.style.borderColor = '#BA1A1A';
            setTimeout(() => {
                otpInput.parentElement.classList.remove('animate-shake');
            }, 400);
        } else {
            verifyBtn.innerHTML = `<span class="material-symbols-outlined animate-spin" data-icon="progress_activity">progress_activity</span>`;
            setTimeout(() => {
                verifyBtn.innerHTML = `Verified!`;
                verifyBtn.classList.replace('bg-berry-red', 'bg-green-700');
                const bottomBtn = document.getElementById('back-btn');
                bottomBtn.textContent = "Finish Registration";
                bottomBtn.classList.replace('border-berry-red', 'bg-berry-red');
                bottomBtn.classList.replace('text-berry-red', 'text-on-primary');
                bottomBtn.classList.remove('border-2');
            }, 1200);
        }
    });

    // Back / Finish Navigation
    document.getElementById('back-btn').addEventListener('click', () => {
        if(document.getElementById('back-btn').textContent.includes("Finish")) {
            alert("Registration Complete! Welcome to the artist community.");
        } else {
            window.history.back();
        }
    });
</script>
</body></html>
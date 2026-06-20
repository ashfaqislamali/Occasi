<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>Occasi - Verify OTP</title>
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
                        "surface-variant": "#f0dede",
                        "surface-container-low": "#fff0f0",
                        "on-tertiary-fixed": "#281800",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "primary-fixed": "#ffdad9",
                        "on-error-container": "#93000a",
                        "surface-dim": "#e7d6d5",
                        "surface-container-lowest": "#ffffff",
                        "secondary-fixed-dim": "#e7bcbc",
                        "outline": "#8a7171",
                        "on-primary-accent": "#D06D60",
                        "on-secondary-fixed-variant": "#5d3f3f",
                        "on-secondary-fixed": "#2c1515",
                        "on-error": "#ffffff",
                        "surface-container": "#fceae9",
                        "secondary-container": "#fed2d2",
                        "surface": "#fff8f7",
                        "on-primary-fixed-variant": "#85202c",
                        "secondary-fixed": "#ffdad9",
                        "primary-container": "#962d37",
                        "on-surface": "#221919",
                        "on-tertiary": "#ffffff",
                        "inverse-on-surface": "#ffedec",
                        "on-primary-container": "#ffb4b5",
                        "surface-container-highest": "#f0dede",
                        "error-container": "#ffdad6",
                        "surface-bright": "#fff8f7",
                        "outline-variant": "#ddc0bf",
                        "secondary": "#775656",
                        "on-background": "#221919",
                        "tertiary-fixed-dim": "#e5c18d",
                        "on-surface-variant": "#574242",
                        "on-secondary": "#ffffff",
                        "inverse-surface": "#382e2e",
                        "surface-container-high": "#f6e4e3",
                        "primary": "#761522",
                        "surface-tint": "#a53841",
                        "blush-surface": "#F4DDDD",
                        "warm-rose": "#FFF8F7",
                        "primary-fixed-dim": "#ffb3b4",
                        "tertiary": "#4f3810",
                        "berry-red": "#962D37",
                        "muted-border": "#857373",
                        "tertiary-fixed": "#ffddae",
                        "on-primary-fixed": "#40000a",
                        "gold-accent": "#FFFFDDAF",
                        "error-red": "#BA1A1A",
                        "tertiary-container": "#694f25",
                        "inverse-primary": "#ffb3b4",
                        "background": "#fff8f7",
                        "on-primary": "#ffffff",
                        "error": "#ba1a1a",
                        "on-tertiary-container": "#e6c28e",
                        "on-secondary-container": "#7a5858"
                    },
                    "borderRadius": {
                        "DEFAULT": "0.25rem",
                        "lg": "0.5rem",
                        "xl": "0.75rem",
                        "full": "9999px"
                    },
                    "spacing": {
                        "stack-sm": "0.5rem",
                        "margin-desktop": "2.5rem",
                        "stack-lg": "2rem",
                        "stack-md": "1rem",
                        "margin-mobile": "1rem",
                        "gutter": "1rem"
                    },
                    "fontFamily": {
                        "title-lg": ["manrope"],
                        "body-sm": ["manrope"],
                        "headline-lg-mobile": ["manrope"],
                        "headline-lg": ["manrope"],
                        "label-sm": ["manrope"],
                        "display-lg": ["manrope"],
                        "title-md": ["manrope"],
                        "label-md": ["manrope"],
                        "body-md": ["manrope"]
                    },
                    "fontSize": {
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                        "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
                        "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                        "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}]
                    }
                }
            }
        }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
            display: inline-block;
            line-height: 1;
            text-transform: none;
            letter-spacing: normal;
            word-wrap: normal;
            white-space: nowrap;
            direction: ltr;
        }
        
        .otp-input::-webkit-outer-spin-button,
        .otp-input::-webkit-inner-spin-button {
            -webkit-appearance: none;
            margin: 0;
        }
        .otp-input {
            -moz-appearance: textfield;
        }

        .henna-overlay {
            background-image: linear-gradient(rgba(150, 45, 55, 0.9), rgba(64, 0, 10, 0.95)), url('https://lh3.googleusercontent.com/aida/AP1WRLs9pz2BTL1GJCHNow1FWSBmqiHiZofTDk7CRfll9xHMTZxCFvv-pjsFmMniOu_1lORJRuEysl_deRpco4ymI5GCpQmB2Xj5iigdT5o5Zs4pyp1nw7QvuJs7duhh3YRc3YFZkXssL5FNNYkxUnj63a-SetI6ftABA89u_uFmC11sOuiXeAIpVe7ViADoQU-4ivQWt2KLA2L8iZyvDybudDSSTgIlrhEGO0OUdbTfhY5B9jqZghx-bk1jEg');
            background-size: cover;
            background-position: center;
        }
    </style>
</head>
<body class="bg-berry-red min-h-screen flex items-center justify-center overflow-hidden font-body-md text-body-md">
<!-- Suppressed Navigation Shell as per focus-journey mandate -->
<div class="henna-overlay fixed inset-0 z-0"></div>
<main class="relative z-10 w-full max-w-md px-margin-mobile flex flex-col items-center text-center">
<!-- Logo Section -->
<div class="mb-stack-lg animate-fade-in">
<img alt="Occasi Logo" class="w-24 h-24 object-contain" src="https://lh3.googleusercontent.com/aida-public/AB6AXuAGN864jlBMsdT4DMb4cGqVguvlY7yTRp7pYwPXxWs8eXsFkVsZDKsGHlbIav1fYHy8eLUFV6JDYRNW1v3EKHnng7Hok8EuTj4ydxd0YczLAbcBSZRmD_qEPdyJxb6J531bddlEIBuhKpdxGSZ52A41XV8UN22XmrUWByrMtkOOHmGyp5CNvKDbp-mCMPmUMkUe2jfU9Oqw0rubO933QaaJdd6OXTZiH5brKGI2JsOpZ1x9PkvPad89MZS147Fh-Q7mq6Vu7PFcIgs"/>
</div>
<!-- Heading Section -->
<div class="mb-stack-lg space-y-stack-sm">
<h1 class="font-display-lg text-display-lg text-warm-rose tracking-tight">Verify OTP</h1>
<p class="font-body-md text-body-md text-warm-rose/80">
                Enter the 6-digit code sent to<br/>
<span class="font-bold text-warm-rose">+91 1234567890</span>
</p>
</div>
<!-- OTP Input Form -->
<form class="w-full space-y-stack-lg" onsubmit="event.preventDefault();">
<div class="flex justify-between gap-gutter md:gap-4" id="otp-container">
<!-- Individual digit inputs for heritage-modernist look -->
<input autocomplete="one-time-code" class="otp-input w-12 h-14 md:w-14 md:h-16 text-center text-title-lg font-title-lg bg-warm-rose/10 border-2 border-warm-rose/30 text-warm-rose rounded-xl focus:border-warm-rose focus:ring-0 focus:bg-warm-rose/20 transition-all outline-none" maxlength="1" pattern="\d*" type="text"/>
<input class="otp-input w-12 h-14 md:w-14 md:h-16 text-center text-title-lg font-title-lg bg-warm-rose/10 border-2 border-warm-rose/30 text-warm-rose rounded-xl focus:border-warm-rose focus:ring-0 focus:bg-warm-rose/20 transition-all outline-none" maxlength="1" pattern="\d*" type="text"/>
<input class="otp-input w-12 h-14 md:w-14 md:h-16 text-center text-title-lg font-title-lg bg-warm-rose/10 border-2 border-warm-rose/30 text-warm-rose rounded-xl focus:border-warm-rose focus:ring-0 focus:bg-warm-rose/20 transition-all outline-none" maxlength="1" pattern="\d*" type="text"/>
<input class="otp-input w-12 h-14 md:w-14 md:h-16 text-center text-title-lg font-title-lg bg-warm-rose/10 border-2 border-warm-rose/30 text-warm-rose rounded-xl focus:border-warm-rose focus:ring-0 focus:bg-warm-rose/20 transition-all outline-none" maxlength="1" pattern="\d*" type="text"/>
<input class="otp-input w-12 h-14 md:w-14 md:h-16 text-center text-title-lg font-title-lg bg-warm-rose/10 border-2 border-warm-rose/30 text-warm-rose rounded-xl focus:border-warm-rose focus:ring-0 focus:bg-warm-rose/20 transition-all outline-none" maxlength="1" pattern="\d*" type="text"/>
<input class="otp-input w-12 h-14 md:w-14 md:h-16 text-center text-title-lg font-title-lg bg-warm-rose/10 border-2 border-warm-rose/30 text-warm-rose rounded-xl focus:border-warm-rose focus:ring-0 focus:bg-warm-rose/20 transition-all outline-none" maxlength="1" pattern="\d*" type="text"/>
</div>
<!-- Primary Action -->
<button class="w-full bg-warm-rose text-berry-red font-title-md text-title-md py-4 rounded-xl shadow-lg hover:bg-white active:scale-95 transition-all duration-200 uppercase tracking-widest" type="submit">
                Verify
            </button>
</form>
<!-- Secondary Action -->
<div class="mt-stack-lg">
<button class="font-label-md text-label-md text-warm-rose hover:text-white underline underline-offset-4 transition-colors">
                Resend OTP
            </button>
</div>
<!-- Atmospheric Footer Detail -->
<div class="fixed bottom-12 opacity-30">
<span class="material-symbols-outlined text-warm-rose text-4xl" style="font-variation-settings: 'FILL' 0;">
                diamond
            </span>
</div>
</main>
<script>
        // Simple micro-interaction for OTP input movement
        const inputs = document.querySelectorAll('.otp-input');
        inputs.forEach((input, index) => {
            input.addEventListener('input', (e) => {
                if (e.target.value.length === 1 && index < inputs.length - 1) {
                    inputs[index + 1].focus();
                }
            });

            input.addEventListener('keydown', (e) => {
                if (e.key === 'Backspace' && !e.target.value && index > 0) {
                    inputs[index - 1].focus();
                }
            });

            // Prevent non-numeric
            input.addEventListener('keypress', (e) => {
                if (!/[0-9]/.test(e.key)) {
                    e.preventDefault();
                }
            });
        });
    </script>
</body></html>
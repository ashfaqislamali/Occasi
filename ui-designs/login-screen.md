HTML Code — 

```<!DOCTYPE html>

<html class="light" lang="en" style=""><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>Occasi | The Immersive Monogram</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=manrope:wght@100..900&amp;display=swap" rel="stylesheet"/>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        
        /* Background treatment synchronized with SCREEN_46 */
        .henna-overlay {
            background-image: linear-gradient(rgba(150, 45, 55, 0.9), rgba(64, 0, 10, 0.95)), url('https://lh3.googleusercontent.com/aida/AP1WRLs9pz2BTL1GJCHNow1FWSBmqiHiZofTDk7CRfll9xHMTZxCFvv-pjsFmMniOu_1lORJRuEysl_deRpco4ymI5GCpQmB2Xj5iigdT5o5Zs4pyp1nw7QvuJs7duhh3YRc3YFZkXssL5FNNYkxUnj63a-SetI6ftABA89u_uFmC11sOuiXeAIpVe7ViADoQU-4ivQWt2KLA2L8iZyvDybudDSSTgIlrhEGO0OUdbTfhY5B9jqZghx-bk1jEg');
            background-size: cover;
            background-position: center;
        }
        
        .glowing-monogram {
            filter: drop-shadow(0 0 15px rgba(229, 193, 141, 0.4));
            animation: pulse-glow 4s ease-in-out infinite;
        }

        @keyframes pulse-glow {
            0%, 100% { filter: drop-shadow(0 0 10px rgba(229, 193, 141, 0.3)); transform: scale(1); }
            50% { filter: drop-shadow(0 0 25px rgba(229, 193, 141, 0.6)); transform: scale(1.02); }
        }

        .carved-input {
            box-shadow: inset 2px 2px 8px rgba(0, 0, 0, 0.4), 
                        inset -1px -1px 2px rgba(255, 255, 255, 0.05);
            background: rgba(34, 25, 25, 0.6);
        }

        .glass-panel {
            background: rgba(34, 25, 25, 0.4);
            backdrop-filter: blur(12px);
            -webkit-backdrop-filter: blur(12px);
            border: 1px solid rgba(255, 255, 255, 0.05);
        }

        .gold-ring {
            border: 2px solid #e5c18d;
            box-shadow: 0 0 10px #e5c18d44;
        }
    </style>
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "surface-dim": "#e7d6d5",
                        "primary-fixed": "#ffdad9",
                        "surface-container": "#fceae9",
                        "on-surface": "#221919",
                        "surface-bright": "#fff8f7",
                        "surface-container-high": "#f6e4e3",
                        "on-tertiary-fixed": "#281800",
                        "surface": "#fff8f7",
                        "tertiary-fixed-dim": "#e5c18d",
                        "error-red": "#BA1A1A",
                        "surface-tint": "#a53841",
                        "outline-variant": "#ddc0bf",
                        "surface-container-highest": "#f0dede",
                        "surface-variant": "#f0dede",
                        "on-primary-fixed-variant": "#85202c",
                        "primary-container": "#962d37",
                        "primary-fixed-dim": "#ffb3b4",
                        "on-error": "#ffffff",
                        "secondary-fixed-dim": "#e7bcbc",
                        "blush-surface": "#F4DDDD",
                        "on-secondary-fixed-variant": "#5d3f3f",
                        "primary": "#761522",
                        "error-container": "#ffdad6",
                        "on-primary-accent": "#D06D60",
                        "surface-container-lowest": "#ffffff",
                        "warm-rose": "#FFF8F7",
                        "secondary-fixed": "#ffdad9",
                        "outline": "#8a7171",
                        "on-background": "#221919",
                        "tertiary-container": "#694f25",
                        "secondary-container": "#fed2d2",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "on-tertiary-container": "#e6c28e",
                        "secondary": "#775656",
                        "inverse-primary": "#ffb3b4",
                        "background": "#fff8f7",
                        "gold-accent": "#FFFFDDAF",
                        "inverse-on-surface": "#ffedec",
                        "on-primary-fixed": "#40000a",
                        "tertiary": "#4f3810",
                        "tertiary-fixed": "#ffddae",
                        "on-error-container": "#93000a",
                        "on-primary": "#ffffff",
                        "on-primary-container": "#ffb4b5",
                        "inverse-surface": "#382e2e",
                        "on-tertiary": "#ffffff",
                        "on-surface-variant": "#574242",
                        "on-secondary": "#ffffff",
                        "berry-red": "#962D37",
                        "on-secondary-fixed": "#2c1515",
                        "surface-container-low": "#fff0f0",
                        "on-secondary-container": "#7a5858",
                        "error": "#ba1a1a",
                        "muted-border": "#857373"
                    },
                    "borderRadius": {
                        "DEFAULT": "0.25rem",
                        "lg": "0.5rem",
                        "xl": "0.75rem",
                        "full": "9999px"
                    },
                    "spacing": {
                        "margin-mobile": "1rem",
                        "gutter": "1rem",
                        "stack-lg": "2rem",
                        "stack-md": "1rem",
                        "stack-sm": "0.5rem",
                        "margin-desktop": "2.5rem"
                    },
                    "fontFamily": {
                        "body-md": ["manrope"],
                        "title-md": ["manrope"],
                        "title-lg": ["manrope"],
                        "label-md": ["manrope"],
                        "headline-lg": ["manrope"],
                        "headline-lg-mobile": ["manrope"],
                        "label-sm": ["manrope"],
                        "display-lg": ["manrope"],
                        "body-sm": ["manrope"]
                    },
                    "fontSize": {
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                        "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
                        "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
                        "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                        "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}]
                    }
                },
            },
        }
    </script>
<style>
        body {
            min-height: max(884px, 100dvh);
        }
    </style>
</head>
<body class="font-body-md text-body-md bg-berry-red min-h-screen flex items-center justify-center overflow-hidden">
<!-- Immersive Background Layer - Synced with SCREEN_46 -->
<div class="henna-overlay fixed inset-0 z-0"></div>
<!-- Main Content Container -->
<main class="relative z-10 w-full max-w-[420px] px-margin-mobile flex flex-col items-center">
<!-- Brand Wordmark -->
<div class="mb-stack-lg flex flex-col items-center">
<div class="h-24 w-auto mb-4 flex items-center justify-center">
<div class="h-24 w-auto flex items-center justify-center">
<img alt="Occasi Wordmark" class="h-full w-auto object-contain glowing-monogram" src="https://lh3.googleusercontent.com/aida-public/AB6AXuCT_wbcDPi4eAtI1AeqCTM88kcpRKRAkcLbiA0lNBpGGvtdzPxvhrTIM7nrU-fXmk2jNNg6LtxERNkjfqQCt1V5SYEDj3JBnKmXjbCJaonmWZltBe53aMDxArJHP_3ILsG97xghz_A1cl3gZ8ISKqlGJUL22DezK9_AXJFNFOfW4Q1hujEcyxdO3t6UUAZNe_dZhvz3bZyUii9Mltm_3MERALLsKnOJ43mBo8rqH0PeUAD2PY_AmUEehsQSDrl3imf0xpRrlad7joA"/>
</div>
</div>
<p class="font-body-sm text-body-sm text-warm-rose/80 text-center px-8">Artful Mehndi &amp; Invitations for Every Occasion.</p>
</div>
<!-- Sophisticated Content Panel -->
<div class="w-full glass-panel rounded-3xl p-8 space-y-stack-md">
<!-- Login Form -->
<section class="w-full">
<div class="text-center mb-6">
<h2 class="font-title-md text-title-md text-primary-fixed-dim">Log In / Sign Up</h2>
</div>
<div class="space-y-4">
<!-- Phone Input -->
<div class="flex flex-col gap-2">
<div class="relative group">
<span class="material-symbols-outlined absolute left-4 top-1/2 -translate-y-1/2 text-outline-variant text-[20px] transition-colors group-focus-within:text-tertiary-fixed-dim">call</span>
<input class="w-full h-14 pl-12 pr-4 carved-input border-none rounded-xl text-primary-fixed font-body-md focus:ring-1 focus:ring-tertiary-fixed-dim/50 transition-all placeholder:text-outline/40 text-center" id="phone" placeholder="Phone Number" type="tel"/>
</div>
<p class="text-[10px] text-outline-variant/60 text-center uppercase tracking-wider">
                        Phone number must be exactly 10 digits
                    </p>
</div>
<!-- Action Button -->
<button class="w-full h-14 bg-berry-red text-on-primary font-title-md text-title-md rounded-xl shadow-lg hover:bg-primary active:scale-[0.98] transition-all flex items-center justify-center gap-2">
                    Continue
                    <span class="material-symbols-outlined text-[18px]">arrow_forward</span>
</button>
</div>
</section>
<!-- Social Entry -->
<div class="w-full">
<div class="relative flex items-center mb-6">
<div class="flex-grow border-t border-outline/20"></div>
<span class="px-4 font-label-sm text-label-sm text-outline-variant uppercase tracking-widest">OR</span>
<div class="flex-grow border-t border-outline/20"></div>
</div>
<!-- Google Sign In -->
<button class="w-full h-14 bg-white text-gray-900 font-title-md text-body-md rounded-xl flex items-center justify-center gap-3 active:scale-[0.98] transition-transform">
<svg fill="none" height="20" viewbox="0 0 24 24" width="20" xmlns="http://www.w3.org/2000/svg">
<path d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z" fill="#4285F4"></path>
<path d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z" fill="#34A853"></path>
<path d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l3.66-2.84z" fill="#FBBC05"></path>
<path d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 12-4.53z" fill="#EA4335"></path>
</svg>
<span class="">Sign In With Google</span>
</button>
</div>
<!-- Footer -->
<footer class="pt-4 text-center">
<a class="text-tertiary-fixed-dim font-title-md hover:underline decoration-tertiary-fixed-dim/30" href="#">Continue as Artist</a>
</footer>
</div>
</main>
<!-- Aesthetic Ambient Floating Elements - Preserve or Subtle Fade for Sync -->
<div class="fixed top-[-10%] right-[-10%] w-[40vw] h-[40vw] rounded-full bg-berry-red/10 blur-[120px] pointer-events-none"></div>
<div class="fixed bottom-[-10%] left-[-10%] w-[30vw] h-[30vw] rounded-full bg-tertiary/10 blur-[100px] pointer-events-none"></div>
<script>
    // Simple input focus interaction to enhance the 'carved' feel
    const phoneInput = document.getElementById('phone');
    phoneInput?.addEventListener('focus', () => {
        phoneInput.parentElement.style.filter = 'drop-shadow(0 0 4px rgba(229, 193, 141, 0.1))';
    });
    phoneInput?.addEventListener('blur', () => {
        phoneInput.parentElement.style.filter = 'none';
    });
</script>
</body></html>```

Figma Design URL —
https://www.figma.com/design/nCbGNH2t4Rr2FzMawiZXvq/Occasi?node-id=201-63&t=v87fm9tgENYLEOeK-4
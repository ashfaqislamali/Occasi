<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0, viewport-fit=cover" name="viewport"/>
<title>Artist Onboarding - Upload Portfolio</title>
<!-- Tailwind CSS -->
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<!-- Material Symbols -->
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<!-- Google Font: Manrope -->
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet"/>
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
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        body {
            font-family: 'Manrope', sans-serif;
            background-color: #FFF8F7;
        }
        .hide-scrollbar::-webkit-scrollbar {
            display: none;
        }
        .hide-scrollbar {
            -ms-overflow-style: none;
            scrollbar-width: none;
        }
    </style>
<style>
    body {
      min-height: max(884px, 100dvh);
    }
  </style>
</head>
<body class="flex flex-col min-h-screen text-on-surface">
<!-- Top Navigation Anchor - Standardized to match Step 1 -->
<header class="bg-primary pt-12 pb-8 px-margin-mobile flex flex-col gap-2 sticky top-0 z-40">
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
      Showcase your best henna work
    </div>
</header>
<main class="flex-grow px-margin-mobile pt-8 pb-32 max-w-2xl mx-auto w-full">
<!-- Step Tracker - Standardized to match Step 1 with Step 2 active -->
<div class="flex justify-center items-center gap-stack-md mb-stack-lg">
<div class="flex flex-col items-center gap-1">
<div class="w-8 h-8 rounded-full bg-berry-red text-white flex items-center justify-center font-label-md text-label-md">
1
</div>
<span class="font-label-sm text-label-sm text-berry-red">Details</span>
</div>
<div class="w-12 h-[1px] bg-berry-red mb-5"></div>
<div class="flex flex-col items-center gap-1">
<div class="w-8 h-8 rounded-full bg-berry-red text-white flex items-center justify-center font-label-md text-label-md shadow-lg">2</div>
<span class="font-label-sm text-label-sm text-berry-red">Portfolio</span>
</div>
<div class="w-12 h-[1px] bg-muted-border mb-5"></div>
<div class="flex flex-col items-center gap-1">
<div class="w-8 h-8 rounded-full bg-surface-variant text-on-surface-variant flex items-center justify-center font-label-md text-label-md border border-muted-border">3</div>
<span class="font-label-sm text-label-sm text-on-surface-variant">Verify</span>
</div>
</div>
<!-- Cover Image Section -->
<section class="mb-stack-lg">
<div class="flex flex-col gap-1 mb-stack-sm">
<h2 class="font-title-md text-title-md">Cover Image *</h2>
<p class="font-body-sm text-body-sm text-on-surface-variant">This will be displayed on your profile card</p>
</div>
<!-- Cover Upload Container -->
<div class="relative group overflow-hidden rounded-xl bg-surface-variant border-2 border-dashed border-outline-variant hover:border-berry-red transition-all cursor-pointer">
<!-- If Image exists -->
<div class="relative aspect-[16/9] w-full" id="cover-preview">
<img alt="Mehndi portfolio preview" class="w-full h-full object-cover" data-alt="A cinematic, close-up photograph of complex and intricate henna artistry being applied to a person's hands and forearms. The lighting is warm and golden, highlighting the fine details of the traditional patterns. The aesthetic is sophisticated and professional, set against a soft-focus background that evokes a celebratory, festive atmosphere. The color palette emphasizes rich browns, warm rose tones, and subtle golden highlights." src="https://lh3.googleusercontent.com/aida-public/AB6AXuCG59yICGMjmbAsTsH36omLB6lxnb3-ym4aV-yKAcHdEvMs5aTR15VYwsR2AoIgUn_8wM_I_3jKZOWanZG8Fa1AF3uoayBMVJ-Zowwe6q9HTUdZUbSGcFfyLp46F3tcHLK_S93nmhSCxHDZicI74f7ZchHmXFAD1snLkY_bnAJRQzswHhTRnu4OMZ3OaPNwuj9VX8M7u-oQG26Q4UQzQfcr4Dkuk3QNdjpqMDvtP1th8Cdl9vk_f_WAq41Z61oViXzJ1AVFcYz_D5Q"/>
<div class="absolute inset-0 bg-black/20 group-hover:bg-black/30 transition-all"></div>
<button class="absolute top-4 right-4 bg-black/50 backdrop-blur-md text-white px-4 py-2 rounded-lg font-label-md text-label-md hover:bg-berry-red transition-colors flex items-center gap-2">
<span class="material-symbols-outlined text-sm">edit</span>
                        Change
                    </button>
</div>
</div>
</section>
<!-- Portfolio Images Section -->
<section class="mb-stack-lg">
<div class="flex flex-col gap-1 mb-stack-sm">
<div class="flex justify-between items-end">
<h2 class="font-title-md text-title-md">2/6 images</h2>
</div>
<p class="font-body-sm text-body-sm text-on-surface-variant">Add photos of your past henna work (minimum 1)</p>
</div>
<!-- Image Grid -->
<div class="grid grid-cols-2 md:grid-cols-3 gap-4 mb-stack-md">
<!-- Image Item 1 -->
<div class="relative aspect-square rounded-xl overflow-hidden group shadow-sm border border-outline-variant">
<img alt="Intricate Mehndi pattern" class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-110" data-alt="A high-quality, professional photograph of a bride's hands decorated with exquisite henna patterns. The background is a soft, dreamy mix of flower petals and warm lights, creating a luxury celebratory mood. The lighting is bright and airy, following a minimalist and tactile design language. The focus is sharp on the fine, artisanal craftsmanship of the dark mahogany-colored henna." src="https://lh3.googleusercontent.com/aida-public/AB6AXuDDJRYSnI0YAiW6nWxvha6S3oB7c2s_gSJPiBFjVIs47dKKoEwYTIQCxb_zMbAZMx5ohpkrkG5MbAxhqxwxv1W4zacWk9poM4k3thepcBhXVcv3MUIupkInR4mbFSM4_ZZWMHG59K7DjdG77Ui-E2j7e3_ef-HbJSApAp5xqKZPzU629cjAyedC7rnYB87eg4hT9168DzKuKoxFX9v-nnEtD9vtBEhVLDN4u1nQUEdOOiLgQbT5lwyml1IOKPpySu-3GWPRveMfx-A"/>
<button class="absolute top-2 right-2 w-7 h-7 bg-black/60 backdrop-blur-sm text-white rounded-full flex items-center justify-center hover:bg-error-red transition-colors">
<span class="material-symbols-outlined text-base">close</span>
</button>
</div>
<!-- Image Item 2 -->
<div class="relative aspect-square rounded-xl overflow-hidden group shadow-sm border border-outline-variant">
<img alt="Henna design on palms" class="w-full h-full object-cover transition-transform duration-500 group-hover:scale-110" data-alt="An elegant digital photograph showcasing a close-up of palm henna designs with floral and geometric motifs. The hands are placed together gracefully against a warm rose-toned fabric. The lighting is natural and diffuse, highlighting the rich texture of the henna paste and the soft skin. The overall feel is one of artisanal beauty and sophisticated tradition, perfectly aligned with a premium digital concierge aesthetic." src="https://lh3.googleusercontent.com/aida-public/AB6AXuDoBz9oAUcbfj0qY9EUBqcegqn36VSyBRh8KtHXoL-gf5s-Xbd5B-ax45rpMEvG--YyxqF4aHFCeHD3XFmr_hMntfFmst2YhR0kC25GCCImDP-vm_NLJRK1l_-dANmBEl2I-UBqyKxDZiACaIhptlUuAYNSuUEaS5eWjNohlaq8fppgGNWx73h7Gb4HW-Th21A5NpwaXTyKMYotiT7FW2yrRBY5WL_eoy-BDT9jF5a3Yk8k2oOdL2gVBSeO5rt_S3VV3V2WFK-fZ80"/>
<button class="absolute top-2 right-2 w-7 h-7 bg-black/60 backdrop-blur-sm text-white rounded-full flex items-center justify-center hover:bg-error-red transition-colors">
<span class="material-symbols-outlined text-base">close</span>
</button>
</div>
<!-- Empty/Upload Slot Placeholder -->
<div class="aspect-square rounded-xl border-2 border-dashed border-outline-variant bg-surface-container flex flex-col items-center justify-center text-on-surface-variant hover:bg-surface-container-high hover:border-berry-red cursor-pointer transition-all group">
<span class="material-symbols-outlined text-4xl mb-2 opacity-50 group-hover:text-berry-red group-hover:opacity-100">add_a_photo</span>
<span class="font-label-sm text-label-sm">Add New</span>
</div>
</div>
<!-- Gallery Button -->
<button class="w-full py-4 border-2 border-outline-variant rounded-xl flex items-center justify-center gap-3 text-berry-red font-title-md text-title-md hover:bg-primary-fixed/20 transition-all active:scale-[0.98]">
<span class="material-symbols-outlined">add</span>
                Select from Gallery
            </button>
</section>
</main>
<!-- Bottom Actions Container -->
<footer class="fixed bottom-0 left-0 w-full bg-white/80 backdrop-blur-lg border-t border-outline-variant/30 px-margin-mobile py-6 z-50">
<div class="max-w-2xl mx-auto flex gap-4">
<button class="flex-1 py-4 px-6 border border-outline-variant rounded-xl font-title-md text-title-md text-secondary hover:bg-surface-variant transition-all active:scale-95 duration-150 ease-in-out">
                Back
            </button>
<button class="flex-[2] py-4 px-6 bg-berry-red text-white rounded-xl font-title-md text-title-md shadow-lg shadow-berry-red/20 hover:opacity-90 transition-all active:scale-95 duration-150 ease-in-out">
                Next
            </button>
</div>
</footer>
<!-- Mini interaction script -->
<script>
        // Placeholder for future logic like image removal or file picking
        const removeButtons = document.querySelectorAll('button .material-symbols-outlined');
        removeButtons.forEach(btn => {
            if (btn.textContent === 'close') {
                btn.closest('button').addEventListener('click', function(e) {
                    const parent = this.closest('.relative');
                    parent.style.opacity = '0';
                    setTimeout(() => parent.style.display = 'none', 300);
                });
            }
        });
    </script>
</body></html>
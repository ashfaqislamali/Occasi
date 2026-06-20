<!DOCTYPE html>

<html class="light" lang="en" style=""><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>Artist Profile Management</title>
<!-- Material Symbols -->
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet"/>
<!-- Tailwind CSS -->
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<script id="tailwind-config">
        tailwind.config = {
            darkMode: "class",
            theme: {
                extend: {
                    "colors": {
                        "error": "#ba1a1a",
                        "tertiary-fixed-dim": "#e5c18d",
                        "background": "#fff8f7",
                        "on-tertiary-container": "#e6c28e",
                        "secondary-fixed": "#ffdad9",
                        "on-secondary-container": "#7a5858",
                        "inverse-on-surface": "#ffedec",
                        "on-primary-fixed": "#40000a",
                        "surface-container": "#fceae9",
                        "berry-red": "#962D37",
                        "on-tertiary": "#ffffff",
                        "primary-fixed": "#ffdad9",
                        "on-surface-variant": "#574242",
                        "on-surface": "#221919",
                        "on-error-container": "#93000a",
                        "surface-container-low": "#fff0f0",
                        "surface": "#fff8f7",
                        "surface-tint": "#a53841",
                        "on-primary": "#ffffff",
                        "on-tertiary-fixed": "#281800",
                        "primary": "#761522",
                        "tertiary-container": "#694f25",
                        "inverse-primary": "#ffb3b4",
                        "on-tertiary-fixed-variant": "#5b421a",
                        "on-background": "#221919",
                        "tertiary": "#4f3810",
                        "tertiary-fixed": "#ffddae",
                        "blush-surface": "#F4DDDD",
                        "primary-container": "#962d37",
                        "surface-bright": "#fff8f7",
                        "surface-dim": "#e7d6d5",
                        "error-red": "#BA1A1A",
                        "gold-accent": "#FFFFDDAF",
                        "primary-fixed-dim": "#ffb3b4",
                        "on-secondary-fixed-variant": "#5d3f3f",
                        "surface-container-high": "#f6e4e3",
                        "outline-variant": "#ddc0bf",
                        "on-primary-container": "#ffb4b5",
                        "error-container": "#ffdad6",
                        "surface-variant": "#f0dede",
                        "on-error": "#ffffff",
                        "outline": "#8a7171",
                        "muted-border": "#857373",
                        "on-secondary": "#ffffff",
                        "surface-container-highest": "#f0dede",
                        "on-primary-accent": "#D06D60",
                        "secondary-fixed-dim": "#e7bcbc",
                        "inverse-surface": "#382e2e",
                        "secondary-container": "#fed2d2",
                        "warm-rose": "#FFF8F7",
                        "on-primary-fixed-variant": "#85202c",
                        "on-secondary-fixed": "#2c1515",
                        "surface-container-lowest": "#ffffff",
                        "secondary": "#775656"
                    },
                    "borderRadius": {
                        "DEFAULT": "0.25rem",
                        "lg": "0.5rem",
                        "xl": "0.75rem",
                        "full": "9999px"
                    },
                    "spacing": {
                        "stack-lg": "2rem",
                        "margin-mobile": "1rem",
                        "stack-sm": "0.5rem",
                        "stack-md": "1rem",
                        "margin-desktop": "2.5rem",
                        "gutter": "1rem"
                    },
                    "fontFamily": {
                        "sans": ["manrope", "sans-serif"],
                        "headline-lg-mobile": ["manrope", "sans-serif"],
                        "body-md": ["manrope", "sans-serif"],
                        "title-lg": ["manrope", "sans-serif"],
                        "display-lg": ["manrope", "sans-serif"],
                        "body-sm": ["manrope", "sans-serif"],
                        "label-sm": ["manrope", "sans-serif"],
                        "headline-lg": ["manrope", "sans-serif"],
                        "label-md": ["manrope", "sans-serif"],
                        "title-md": ["manrope", "sans-serif"]
                    },
                    "fontSize": {
                        "headline-lg-mobile": ["25px", {"lineHeight": "32px", "fontWeight": "700"}],
                        "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}],
                        "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
                        "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
                        "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
                        "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
                        "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
                        "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
                        "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}]
                    }
                },
            },
        }
    </script>
<style>
        .material-symbols-outlined {
            font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24;
        }
        .portfolio-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
            gap: 12px;
        }
        @media (min-width: 768px) {
            .portfolio-grid {
                grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
            }
        }
        .glass-overlay {
            background: rgba(255, 255, 255, 0.15);
            backdrop-filter: blur(8px);
            -webkit-backdrop-filter: blur(8px);
        }
        input:focus {
            outline: none;
            box-shadow: none;
        }
        body {
            font-family: 'manrope', sans-serif;
        }
        input, button, select, textarea {
            font-family: 'manrope', sans-serif;
        }
    </style>
</head>
<body class="bg-surface font-sans text-on-surface selection:bg-berry-red selection:text-white">
<!-- Top App Bar -->
<header class="sticky top-0 z-50 bg-surface/80 backdrop-blur-md flex justify-between items-center px-4 md:px-margin-desktop py-4 w-full">
<div class="flex items-center gap-4">
<button class="p-2 rounded-full hover:bg-surface-variant/50 active:scale-95 transition-all text-on-surface">
<span class="material-symbols-outlined">arrow_back</span>
</button>
<h1 class="font-headline-lg-mobile text-headline-lg-mobile text-primary">Artist Profile</h1>
</div>
<button class="px-8 py-2 bg-berry-red text-white rounded-xl font-label-md text-label-md shadow-sm hover:opacity-90 active:scale-[0.98] transition-all">Save</button>
</header>
<main class="max-w-[1140px] mx-auto pb-stack-lg">
<!-- Cover Image Management -->
<section class="px-4 md:px-0 mb-8">
<div class="relative w-full h-[240px] md:h-[360px] rounded-xl overflow-hidden bg-surface-container-highest group">
<img alt="Profile Cover" class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida/AP1WRLtgu49Oec5DmpPsobtg1RX-Et-q-bE0678cH_jpgYwRTDX1j-0joRmStTP7x8xBlE6HuxF0QdyF-ZeYreQ4vQeL5pZXNRJebH-DAk1pmJbYQyjjASxmuBJmuMP_a7Vig8NIwGGKYpfpuIg6LRXgGUVxverGbCyRjhMvaTnUduKyUCYz6ZPWjn7tbGoHFpDHqXgxXSNVbh_H7Ks0QAeDTHRk-jWePpi-OQewHAeFBg5TcPqUsXcCVVAK3mo"/>
<div class="absolute inset-0 bg-black/20 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity duration-300">
<button class="flex items-center gap-2 px-5 py-2.5 glass-overlay text-white rounded-full font-label-md text-label-md border border-white/30 hover:bg-white/20 transition-colors">
<span class="material-symbols-outlined">photo_camera</span>
                        Change Cover
                    </button>
</div>
<!-- Mobile Persistent Action -->
<button class="md:hidden absolute bottom-4 right-4 p-3 bg-white shadow-lg rounded-full text-berry-red active:scale-90 transition-transform">
<span class="material-symbols-outlined">edit</span>
</button>
</div>
<p class="mt-2 text-body-sm text-on-surface-variant px-2">Cover Image: Showcase your own genuine, high-quality work to attract more users.</p>
</section>
<div class="px-4 md:px-0 grid grid-cols-1 lg:grid-cols-12 gap-8">
<!-- Artist Info & Settings (Left Column) -->
<div class="lg:col-span-4 space-y-8">
<!-- Artist Identity -->
<div class="space-y-4">
<div class="relative">
<label class="block font-label-md text-label-md text-on-surface-variant mb-2 ml-1">Display Name</label>
<div class="flex items-center bg-surface-container-low border border-muted-border rounded-xl px-4 py-3 focus-within:ring-1 focus-within:ring-berry-red transition-all">
<span class="material-symbols-outlined text-outline mr-3 text-[20px]">person</span>
<input class="bg-transparent w-full text-body-md border-none p-0 focus:ring-0" type="text" value="Aisha's Mehndi"/>
</div>
</div>
</div>
<!-- Pricing Management -->
<div class="bg-surface-container p-6 rounded-xl border border-outline-variant/30">
<div class="flex items-center justify-between mb-6">
<h2 class="font-title-lg text-title-lg text-on-surface">Service Pricing</h2>
<span class="material-symbols-outlined text-berry-red">payments</span>
</div>
<div class="space-y-8">
<!-- Hand Designs Sub-section -->
<div>
<h3 class="font-title-md text-title-md text-berry-red mb-4 flex items-center gap-2">
<span class="material-symbols-outlined text-[20px]">front_hand</span>
            Hand Designs
        </h3>
<div class="grid grid-cols-2 gap-4">
<div class="relative">
<div class="relative">
<span class="absolute left-4 top-1/2 -translate-y-1/2 font-bold text-on-surface">₹</span>
<input class="w-full bg-surface-container-low border border-muted-border rounded-xl pl-8 pr-4 py-3 text-body-md font-bold text-on-surface focus:ring-1 focus:ring-berry-red transition-all" id="price-hand-simple" type="number" value="100"/>
<label class="absolute -top-2.5 left-3 bg-surface-container px-1 font-label-md text-label-md text-on-surface-variant" for="price-hand-simple">Simple</label>
</div>
</div>
<div class="relative">
<div class="relative">
<span class="absolute left-4 top-1/2 -translate-y-1/2 font-bold text-on-surface">₹</span>
<input class="w-full bg-surface-container-low border border-muted-border rounded-xl pl-8 pr-4 py-3 text-body-md font-bold text-on-surface focus:ring-1 focus:ring-berry-red transition-all" id="price-hand-mid" type="number" value="500"/>
<label class="absolute -top-2.5 left-3 bg-surface-container px-1 font-label-md text-label-md text-on-surface-variant" for="price-hand-mid">Detailed</label>
</div>
</div>
<div class="relative">
<div class="relative">
<span class="absolute left-4 top-1/2 -translate-y-1/2 font-bold text-on-surface">₹</span>
<input class="w-full bg-surface-container-low border border-muted-border rounded-xl pl-8 pr-4 py-3 text-body-md font-bold text-on-surface focus:ring-1 focus:ring-berry-red transition-all" id="price-hand-complex" type="number" value="1500"/>
<label class="absolute -top-2.5 left-3 bg-surface-container px-1 font-label-md text-label-md text-on-surface-variant" for="price-hand-complex">Heavy</label>
</div>
</div>
<div class="relative">
<div class="relative">
<span class="absolute left-4 top-1/2 -translate-y-1/2 font-bold text-on-surface">₹</span>
<input class="w-full bg-surface-container-low border border-muted-border rounded-xl pl-8 pr-4 py-3 text-body-md font-bold text-on-surface focus:ring-1 focus:ring-berry-red transition-all" id="price-hand-bridal" type="number" value="5000"/>
<label class="absolute -top-2.5 left-3 bg-surface-container px-1 font-label-md text-label-md text-on-surface-variant" for="price-hand-bridal">Bridal</label>
</div>
</div>
</div>
</div>
<!-- Feet Designs Sub-section -->
<div>
<h3 class="font-title-md text-title-md text-berry-red mb-4 flex items-center gap-2">
<span class="material-symbols-outlined text-[20px]">footprint</span>
            Feet Designs
        </h3>
<div class="grid grid-cols-2 gap-4">
<div class="relative">
<div class="relative">
<span class="absolute left-4 top-1/2 -translate-y-1/2 font-bold text-on-surface">₹</span>
<input class="w-full bg-surface-container-low border border-muted-border rounded-xl pl-8 pr-4 py-3 text-body-md font-bold text-on-surface focus:ring-1 focus:ring-berry-red transition-all" id="price-feet-simple" type="number" value="150"/>
<label class="absolute -top-2.5 left-3 bg-surface-container px-1 font-label-md text-label-md text-on-surface-variant" for="price-feet-simple">Simple</label>
</div>
</div>
<div class="relative">
<div class="relative">
<span class="absolute left-4 top-1/2 -translate-y-1/2 font-bold text-on-surface">₹</span>
<input class="w-full bg-surface-container-low border border-muted-border rounded-xl pl-8 pr-4 py-3 text-body-md font-bold text-on-surface focus:ring-1 focus:ring-berry-red transition-all" id="price-feet-mid" type="number" value="700"/>
<label class="absolute -top-2.5 left-3 bg-surface-container px-1 font-label-md text-label-md text-on-surface-variant" for="price-feet-mid">Detailed</label>
</div>
</div>
<div class="relative">
<div class="relative">
<span class="absolute left-4 top-1/2 -translate-y-1/2 font-bold text-on-surface">₹</span>
<input class="w-full bg-surface-container-low border border-muted-border rounded-xl pl-8 pr-4 py-3 text-body-md font-bold text-on-surface focus:ring-1 focus:ring-berry-red transition-all" id="price-feet-complex" type="number" value="2000"/>
<label class="absolute -top-2.5 left-3 bg-surface-container px-1 font-label-md text-label-md text-on-surface-variant" for="price-feet-complex">Heavy</label>
</div>
</div>
<div class="relative">
<div class="relative">
<span class="absolute left-4 top-1/2 -translate-y-1/2 font-bold text-on-surface">₹</span>
<input class="w-full bg-surface-container-low border border-muted-border rounded-xl pl-8 pr-4 py-3 text-body-md font-bold text-on-surface focus:ring-1 focus:ring-berry-red transition-all" id="price-feet-bridal" type="number" value="6000"/>
<label class="absolute -top-2.5 left-3 bg-surface-container px-1 font-label-md text-label-md text-on-surface-variant" for="price-feet-bridal">Bridal</label>
</div>
</div>
</div>
</div>
</div>
<p class="mt-6 text-body-md text-on-surface-variant">Set competitive rates for different complexity levels to attract a wider range of clients.</p>
</div>
</div>
<!-- Portfolio Management (Right Column) -->
<div class="lg:col-span-8">
<div class="bg-surface rounded-xl">
<div class="flex items-center justify-between mb-6 px-2">
<div>
<h2 class="font-title-lg text-title-lg text-on-surface">Portfolio Highlights</h2>
<p class="text-body-sm text-on-surface-variant">Manage your gallery (Max 12 images)</p>
</div>
<button class="flex items-center gap-2 text-berry-red font-title-md text-title-md hover:underline decoration-2 underline-offset-4 transition-all">
<span class="material-symbols-outlined text-[18px]">grid_view</span>
                            Reorder
                        </button>
</div>
<div class="portfolio-grid">
<!-- Add New Tile -->
<button class="aspect-square flex flex-col items-center justify-center rounded-xl border-2 border-dashed border-outline-variant bg-surface-container-low hover:bg-surface-container-high hover:border-berry-red text-outline hover:text-berry-red transition-all duration-300">
<span class="material-symbols-outlined text-[32px] mb-2">add_circle</span>
<span class="font-title-md text-title-md">Add New</span>
</button>
<!-- Existing Items -->
<div class="relative aspect-square group rounded-xl overflow-hidden">
<img class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida-public/AB6AXuCVk1cgD2jpD7K5uBXKmphH-18LY2e5fhEzGbpaogvRmRQ6L80uLnJHRaMgcU0u6BxKRPwQAo0Y0DuaOb4hyseo-p5p4e-342QmnBCqwqL4lgBM6jNxI6_S1Kn6cNXAAHMmeAKCRMXOk6t37if7g89S6zYzE_XSWQPtbxWYRjot8FImcng8FwFSfBEvOevlvdYoCjukoMtYtMJMyqtnaA_2OgStMrQmLxsfN5MBa7ZJtT208fqYhxJ_5vapJ5KsXEcX8UzE5404WeY"/>
<div class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-3">
<button class="p-2 bg-white/20 glass-overlay rounded-lg text-white">
<span class="material-symbols-outlined">visibility</span>
</button>
<button class="p-2 bg-error-container text-on-error-container rounded-lg">
<span class="material-symbols-outlined">delete</span>
</button>
</div>
</div>
<div class="relative aspect-square group rounded-xl overflow-hidden">
<img class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida-public/AB6AXuDqBcfVwUx4fRRGgqwCuUpGSuNxsfwWe6hFJ2OWGrJWyIN71nbq5MWDuRc-dFDkxUYmQ1hxanXzpf97jYX0dzp6EgZ3ZQE1YzY0fD-w9o5dOEFw9Myv4f4MWcKXzgny3bpxhvDqa7EGJ8-qPp8SrKMfK0Uqj4e21NnlfKLsdCKDjVnt0lqrdVupMFfMLbasMRymLYXlBJVPdJeexBEKfddvSwzYAa-rxe7kzQvLAOPdT56fmEohpH1L8-1--6REOtNxG0pCKBHOIEA"/>
<div class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-3">
<button class="p-2 bg-white/20 glass-overlay rounded-lg text-white">
<span class="material-symbols-outlined">visibility</span>
</button>
<button class="p-2 bg-error-container text-on-error-container rounded-lg">
<span class="material-symbols-outlined">delete</span>
</button>
</div>
</div>
<div class="relative aspect-square group rounded-xl overflow-hidden">
<img class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida-public/AB6AXuBmBZ-q6jlyP0Q73sY0WNa3TYCtMviFtaunxvVkmxkjLWLgTu9FtqxE2NIsML_K_RzqYK_4PSf0hOJlNrLpdxDjopdXooP-voa-ybvVMeOHV6LsJabA9w9h3ByfKJWY02Vv1RjyR1jXG8COMK_IIxajbnaL8O67ncN6zForj07rZSaaJQpMr93-jX-ZziVsHXVjcibrlHnmAYYcvtEOzQds99DgY0rM4aLYAmfwHVDogLqi034DiWRptGD9ASNK8vDcHwHwds-I0Vs"/>
<div class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-3">
<button class="p-2 bg-white/20 glass-overlay rounded-lg text-white">
<span class="material-symbols-outlined">visibility</span>
</button>
<button class="p-2 bg-error-container text-on-error-container rounded-lg">
<span class="material-symbols-outlined">delete</span>
</button>
</div>
</div>
<div class="relative aspect-square group rounded-xl overflow-hidden">
<img class="w-full h-full object-cover" src="https://lh3.googleusercontent.com/aida-public/AB6AXuAaJTBm-aTzwLcmh922FM8XkgIAroN-iX4ohBnQVD0VM79vrJVK8O9FgFXSN1EcNtCZE4cPC7yDHGy2ES7HHgVGZ-WZGmR8X5KMhhCxrUsQHKVRk7Rjkyi9n0n-SaE7t9SfgEei_lSvYj9YFZlh9vBEThsSC1JwBskNbHN_e_VxAZSntrfvvkkn89Y7HKbw789UJaID-JLBmiEpXDCyDj2Kk1Wcr3h0_snBJmDnsLpR9lc9V35ZmU4OU_niJCrDEUXX4vAsfg1Doak"/>
<div class="absolute inset-0 bg-black/40 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-3">
<button class="p-2 bg-white/20 glass-overlay rounded-lg text-white">
<span class="material-symbols-outlined">visibility</span>
</button>
<button class="p-2 bg-error-container text-on-error-container rounded-lg">
<span class="material-symbols-outlined">delete</span>
</button>
</div>
</div>
</div>
<!-- Limits & Help -->
<div class="mt-8 p-6 bg-surface-variant rounded-xl border border-outline-variant/20 flex flex-col">
<div class="flex items-start gap-4">
<span class="material-symbols-outlined text-primary mt-0.5">info</span>
<div>
<p class="font-title-lg text-title-lg text-on-surface mb-2">Portfolio Tips</p>
<p class="text-body-md text-on-surface-variant">High-quality images of your own work with natural lighting attract 3x more bookings.</p>
</div>
</div>
</div>
</div>
</div>
</div>
</main>
<!-- Success Toast (Hidden by default) -->
<div class="fixed bottom-8 left-1/2 -translate-x-1/2 bg-inverse-surface text-inverse-on-surface px-6 py-3 rounded-full flex items-center gap-3 shadow-2xl opacity-0 translate-y-4 transition-all duration-300 pointer-events-none" id="save-toast">
<span class="material-symbols-outlined text-green-400">check_circle</span>
<span class="font-title-md text-title-md">Profile updated successfully!</span>
</div>
<script>
        // Micro-interaction for the Save button
        const saveBtn = document.querySelector('header button.bg-berry-red');
        const toast = document.getElementById('save-toast');

        saveBtn.addEventListener('click', () => {
            const originalContent = saveBtn.innerHTML;
            saveBtn.innerHTML = '<span class="material-symbols-outlined animate-spin text-[20px]">sync</span>';
            
            setTimeout(() => {
                saveBtn.innerHTML = originalContent;
                toast.classList.remove('opacity-0', 'translate-y-4', 'pointer-events-none');
                toast.classList.add('opacity-100', 'translate-y-0');
                
                setTimeout(() => {
                    toast.classList.add('opacity-0', 'translate-y-4', 'pointer-events-none');
                    toast.classList.remove('opacity-100', 'translate-y-0');
                }, 3000);
            }, 800);
        });

        // Simple scale effect on portfolio items
        document.querySelectorAll('.portfolio-grid > div').forEach(item => {
            item.addEventListener('mousedown', () => {
                item.style.transform = 'scale(0.96)';
            });
            item.addEventListener('mouseup', () => {
                item.style.transform = 'scale(1)';
            });
        });
    </script>
</body></html>
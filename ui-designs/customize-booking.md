<!DOCTYPE html>

<html lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>Customize Booking - Occasi</title>
<!-- Tailwind CSS v3 CDN -->
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<!-- Google Fonts: Manrope -->
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@400;500;600;700;800&amp;display=swap" rel="stylesheet"/>
<script>
    tailwind.config = {
      theme: {
        extend: {
          colors: {
            'berry-red': '#962D37',
            'warm-rose': '#FAF5F5',
            'soft-gray': '#F3F4F6',
            'deep-brown': '#2D2424',
          },
          fontFamily: {
            sans: ['Manrope', 'sans-serif'],
          },
        }
      }
    }
  </script>
<style data-purpose="custom-layout">
    body {
      background-color: #FAF5F5;
      font-family: 'Manrope', sans-serif;
      -webkit-tap-highlight-color: transparent;
    }
    .hide-scrollbar::-webkit-scrollbar {
      display: none;
    }
    .hide-scrollbar {
      -ms-overflow-style: none;
      scrollbar-width: none;
    }
    /* Sticky footer shadow */
    .footer-shadow {
      box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.05);
    }
  </style>
</head>
<body class="min-h-screen pb-32">
<!-- BEGIN: MainHeader -->
<header class="sticky top-0 z-50 bg-warm-rose/95 backdrop-blur-md px-4 py-4 flex items-center">
<button aria-label="Go back" class="w-10 h-10 flex items-center justify-center rounded-full bg-berry-red text-white shadow-sm">
<svg class="h-6 w-6" fill="none" stroke="currentColor" viewbox="0 0 24 24" xmlns="http://www.w3.org/2000/svg">
<path d="M15 19l-7-7 7-7" stroke-linecap="round" stroke-linejoin="round" stroke-width="2"></path>
</svg>
</button>
<h1 class="ml-4 text-xl font-bold text-berry-red" data-purpose="page-title">Customize Booking</h1>
</header>
<!-- END: MainHeader -->
<main class="px-4 space-y-8 mt-2">
<!-- BEGIN: SelectedDesign -->
<section data-purpose="selected-design-summary">
<h2 class="text-lg font-bold text-deep-brown mb-4">Selected Design</h2>
<div class="bg-white rounded-2xl p-4 flex gap-4 shadow-sm border border-rose-100">
<img alt="Elegant Floral Hand Design" class="w-24 h-24 object-cover rounded-xl shrink-0" src="https://lh3.googleusercontent.com/aida-public/AB6AXuDr0yVEDLSmd6pasr9ExWNw5Eh6NR3WOTEdoywzPUJ9LOwiRmUHX38BjGl-hBWqOtQ4niYK40cj9gSCZSlScyIEuLLncN4RiQqFTFKr-DaQzFWr70UPaTFIMAs5LgHIFiS4MSYTwzOvOfyamiGRG8PU6N9noRhMdufoeu5HEdhpDm4Q27w1WzaSxPyDAQTuZVds7gEFyPWIgCVMlg22_IFjWB2eML2e7CORj-kW01gm4Wud10FlARKnjCavC9P6AClGut8gFJc_t90"/>
<div class="flex flex-col justify-center">
<h3 class="text-base font-bold text-deep-brown">Elegant Floral Hand Design</h3>
<p class="text-sm text-gray-500 mb-2">Hands Henna</p>
<span class="inline-block px-3 py-1 bg-rose-100 text-berry-red text-xs font-bold rounded-md w-fit">
            Mid
          </span>
</div>
</div>
</section>
<!-- END: SelectedDesign -->
<!-- BEGIN: CrossSellSection -->
<section data-purpose="cross-sell-carousel">
<div class="flex justify-between items-center mb-4">
<div>
<h2 class="text-lg font-bold text-deep-brown leading-tight">Add Feet Design?</h2>
<p class="text-sm text-gray-400">Complete your look with a design for your feet</p>
</div>
<a class="text-berry-red font-bold text-sm" href="#">Show All</a>
</div>
<div class="flex overflow-x-auto gap-4 hide-scrollbar -mx-4 px-4">
<!-- Feet Design Card 1 -->
<div class="min-w-[160px] max-w-[160px] bg-white rounded-2xl p-2 shadow-sm border border-rose-100 flex-shrink-0">
<img alt="Simple Feet" class="w-full aspect-[4/5] object-cover rounded-xl mb-3" src="https://lh3.googleusercontent.com/aida-public/AB6AXuDxh9AYW9NYVIUtze2aCBU0M8XXBO1nX9M0bk17oPlzdzuZ9pKah31UxwFTbEpqKuw3rxQ689hpfqsb5mwP9E6Os6F50yZAkwiuojFKYTNWL7Gkz3Yxq-tCQpqzqQ1Xf2cLkG3FN3vINT2RUY9CYcUwjjHHK4Bq-DBJrYD4zHcRBH3TEIPwBElj3gSbOVq4xej822eOoC3SLXfWbuYD6Y06FkVNP8W6dyZ0Q0C9N5WnuK8OcuR02zsxf2FUs1qmTddON39wvXb_d4g"/>
<div class="px-1">
<h4 class="text-sm font-bold text-deep-brown truncate">Simple Feet ...</h4>
<div class="flex justify-between items-center mt-1">
<span class="text-[10px] text-gray-400">Simple</span>
<span class="text-[10px] font-bold text-berry-red">From ₹0</span>
</div>
</div>
</div>
<!-- Feet Design Card 2 (Active/Selected) -->
<div class="min-w-[160px] max-w-[160px] bg-white rounded-2xl p-2 shadow-sm border-2 border-berry-red relative flex-shrink-0">
<div class="absolute top-4 right-4 bg-berry-red rounded-full p-0.5 text-white">
<svg class="h-3 w-3" fill="currentColor" viewbox="0 0 20 20" xmlns="http://www.w3.org/2000/svg">
<path clip-rule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" fill-rule="evenodd"></path>
</svg>
</div>
<img alt="Bridal Feet" class="w-full aspect-[4/5] object-cover rounded-xl mb-3" src="https://lh3.googleusercontent.com/aida-public/AB6AXuArAsHJtFp_OHHpSlEj3uwPleS09sLTQjm8KssHz9rsFM5_zXgc53pXy6Kn76qdwNujtXGDpq9RwYBM8gF2uPW6PjdVNpfhi93YlCM1HfptQHgZ9aXcvcabBfr7MyKZTfyKcyYsw92PR4m2Kh4lG1L6fWD3OuZlTGpdmi1QL2hOXh4nHnRaPA5z2tMLPoJhXTCeq33unfsfcbCD5vtV0H9SndSFgrkAhIusjwTmXODKlhWUauvrdd9E8SKh6CdB7o68s9XYxY6p_IY"/>
<div class="px-1">
<h4 class="text-sm font-bold text-deep-brown truncate">Bridal Feet D...</h4>
<div class="flex justify-between items-center mt-1">
<span class="text-[10px] text-gray-400">Complex</span>
<span class="text-[10px] font-bold text-berry-red">From ₹0</span>
</div>
</div>
</div>
<!-- Feet Design Card 3 -->
<div class="min-w-[160px] max-w-[160px] bg-white rounded-2xl p-2 shadow-sm border border-rose-100 flex-shrink-0">
<img alt="Modern Feet" class="w-full aspect-[4/5] object-cover rounded-xl mb-3" src="https://lh3.googleusercontent.com/aida-public/AB6AXuAUwnvCozXbcEBg_9Eeqpnh310N0IUd2Dg_RjLBktmCf-lcRf2id5SmoidOZO2V4gxlriBYrJT17Q5OUuwx6rpHzLOTro9Bm5Pg2W2P7f7cJQSC9jKZN0bt8QEk-iu6FFRH_y7WiHFsX4fiIT3fzoLGTC_pQRD5P1wrL2_D3Jm4OGmWl4m_yzDJ6ZWMBGGM3ivyWNK8UumY_QdVPY36_t2-HiNF0AjunSOXJG6e6jPb1e8DqgDPBL1F40CB9032EdRcu4bUvBrHXoI"/>
<div class="px-1">
<h4 class="text-sm font-bold text-deep-brown truncate">Modern Fee...</h4>
<div class="flex justify-between items-center mt-1">
<span class="text-[10px] text-gray-400">Simple</span>
<span class="text-[10px] font-bold text-berry-red">From...</span>
</div>
</div>
</div>
</div>
</section>
<!-- END: CrossSellSection -->
<!-- BEGIN: CoverageOptions -->
<section data-purpose="hand-coverage-selection">
<h2 class="text-lg font-bold text-deep-brown leading-tight">Hand Coverage Options</h2>
<p class="text-sm text-gray-400 mb-4">Select which side of your hands you want coverage</p>
<div class="grid grid-cols-3 gap-3">
<!-- Option: Front -->
<button class="flex flex-col items-center justify-center py-4 px-2 rounded-xl bg-white border border-rose-200 text-deep-brown hover:border-berry-red transition-colors" data-purpose="selection-tile">
<span class="text-base font-bold">Front</span>
<span class="text-[10px] text-gray-400">Front of Hand</span>
</button>
<!-- Option: Back -->
<button class="flex flex-col items-center justify-center py-4 px-2 rounded-xl bg-white border border-rose-200 text-deep-brown hover:border-berry-red transition-colors" data-purpose="selection-tile">
<span class="text-base font-bold">Back</span>
<span class="text-[10px] text-gray-400">Back of Hand</span>
</button>
<!-- Option: Both (Active) -->
<button class="flex flex-col items-center justify-center py-4 px-2 rounded-xl bg-berry-red text-white shadow-md shadow-rose-200" data-purpose="selection-tile-active">
<span class="text-base font-bold">Both Sides</span>
<span class="text-[10px] text-rose-100">Front &amp; Back</span>
</button>
</div>
</section>
<!-- END: CoverageOptions -->
</main>
<!-- BEGIN: StickyFooter -->
<footer class="fixed bottom-0 left-0 right-0 bg-white footer-shadow px-4 pt-6 pb-10 rounded-t-[32px] z-[60]" data-purpose="booking-action-bar">
<div class="flex justify-between items-end mb-6">
<div>
<p class="text-xs text-gray-400">Starting From</p>
<p class="text-2xl font-extrabold text-berry-red">₹ 500</p>
</div>
<div class="text-right">
<p class="text-lg font-bold text-deep-brown">Hands + Feet</p>
</div>
</div>
<button class="w-full bg-berry-red text-white font-bold py-4 rounded-2xl shadow-lg shadow-berry-red/20 active:scale-[0.98] transition-transform">
      Select Artist
    </button>
</footer>
<!-- END: StickyFooter -->
<!-- BEGIN: NavigationBarSpacer -->
<!-- Mimics iOS home indicator area or extra padding for visual balance -->
<div class="fixed bottom-0 w-full h-2 bg-black/5 pointer-events-none"></div>
<!-- END: NavigationBarSpacer -->
</body></html>
<!DOCTYPE html>

<html class="light" lang="en"><head>
<meta charset="utf-8"/>
<meta content="width=device-width, initial-scale=1.0" name="viewport"/>
<title>Reset Password - Occasi</title>
<script src="https://cdn.tailwindcss.com?plugins=forms,container-queries"></script>
<link href="https://fonts.googleapis.com/css2?family=Manrope:wght@200;300;400;500;600;700;800&amp;display=swap" rel="stylesheet"/>
<link href="https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined:wght,FILL@100..700,0..1&amp;display=swap" rel="stylesheet"/>
<script id="tailwind-config">
    tailwind.config = {
      darkMode: "class",
      theme: {
        extend: {
          "colors": {
            "on-surface-variant": "#574242",
            "on-error": "#ffffff",
            "on-secondary-fixed": "#2c1515",
            "tertiary-container": "#694f25",
            "on-primary": "#ffffff",
            "blush-surface": "#F4DDDD",
            "surface-container-low": "#fff0f0",
            "surface-tint": "#a53841",
            "secondary": "#775656",
            "surface-container-highest": "#f0dede",
            "surface-bright": "#fff8f7",
            "muted-border": "#857373",
            "primary-fixed": "#ffdad9",
            "on-primary-fixed": "#40000a",
            "secondary-container": "#fed2d2",
            "on-secondary": "#ffffff",
            "on-primary-accent": "#D06D60",
            "berry-red": "#962D37",
            "inverse-on-surface": "#ffedec",
            "secondary-fixed": "#ffdad9",
            "primary-fixed-dim": "#ffb3b4",
            "secondary-fixed-dim": "#e7bcbc",
            "inverse-primary": "#ffb3b4",
            "on-background": "#221919",
            "primary": "#761522",
            "primary-container": "#962d37",
            "inverse-surface": "#382e2e",
            "tertiary": "#4f3810",
            "error-container": "#ffdad6",
            "on-tertiary": "#ffffff",
            "surface-container-lowest": "#ffffff",
            "on-tertiary-fixed": "#281800",
            "on-tertiary-container": "#e6c28e",
            "on-tertiary-fixed-variant": "#5b421a",
            "on-secondary-fixed-variant": "#5d3f3f",
            "on-primary-container": "#ffb4b5",
            "on-error-container": "#93000a",
            "error": "#ba1a1a",
            "background": "#fff8f7",
            "surface-variant": "#f0dede",
            "tertiary-fixed-dim": "#e5c18d",
            "on-secondary-container": "#7a5858",
            "on-primary-fixed-variant": "#85202c",
            "error-red": "#BA1A1A",
            "tertiary-fixed": "#ffddae",
            "warm-rose": "#FFF8F7",
            "outline-variant": "#ddc0bf",
            "surface-dim": "#e7d6d5",
            "surface": "#fff8f7",
            "gold-accent": "#FFFFDDAF",
            "surface-container": "#fceae9",
            "on-surface": "#221919",
            "surface-container-high": "#f6e4e3",
            "outline": "#8a7171"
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
            "stack-md": "1rem",
            "stack-lg": "2rem",
            "margin-mobile": "1rem",
            "stack-sm": "0.5rem"
          },
          "fontFamily": {
            "label-md": ["manrope"],
            "title-md": ["manrope"],
            "headline-lg-mobile": ["manrope"],
            "label-sm": ["manrope"],
            "display-lg": ["manrope"],
            "title-lg": ["manrope"],
            "headline-lg": ["manrope"],
            "body-sm": ["manrope"],
            "body-md": ["manrope"]
          },
          "fontSize": {
            "label-md": ["13px", {"lineHeight": "16px", "fontWeight": "500"}],
            "title-md": ["16px", {"lineHeight": "28px", "fontWeight": "600"}],
            "headline-lg-mobile": ["22px", {"lineHeight": "32px", "fontWeight": "700"}],
            "label-sm": ["11px", {"lineHeight": "16px", "fontWeight": "300"}],
            "display-lg": ["32px", {"lineHeight": "64px", "fontWeight": "800"}],
            "title-lg": ["19px", {"lineHeight": "28px", "fontWeight": "700"}],
            "headline-lg": ["25px", {"lineHeight": "40px", "fontWeight": "700"}],
            "body-sm": ["14px", {"lineHeight": "20px", "fontWeight": "200"}],
            "body-md": ["16px", {"lineHeight": "24px", "fontWeight": "400"}]
          }
        },
      },
    }
  </script>
<style>
    .material-symbols-outlined { font-variation-settings: 'FILL' 0, 'wght' 400, 'GRAD' 0, 'opsz' 24; }
    .heritage-bg {
      background-image: linear-gradient(rgba(118, 21, 34, 0.85), rgba(64, 0, 10, 0.9)), url('https://lh3.googleusercontent.com/aida/AP1WRLs9pz2BTL1GJCHNow1FWSBmqiHiZofTDk7CRfll9xHMTZxCFvv-pjsFmMniOu_1lORJRuEysl_deRpco4ymI5GCpQmB2Xj5iigdT5o5Zs4pyp1nw7QvuJs7duhh3YRc3YFZkXssL5FNNYkxUnj63a-SetI6ftABA89u_uFmC11sOuiXeAIpVe7ViADoQU-4ivQWt2KLA2L8iZyvDybudDSSTgIlrhEGO0OUdbTfhY5B9jqZghx-bk1jEg');
      background-size: cover;
      background-position: center;
      position: relative;
    }
    .glass-input {
      background: rgba(255, 248, 247, 0.08);
      border: 1px solid rgba(255, 248, 247, 0.3);
      transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    }
    .glass-input:focus-within {
      background: rgba(255, 248, 247, 0.12);
      border-color: rgba(255, 248, 247, 0.8);
      box-shadow: 0 0 15px rgba(255, 248, 247, 0.1);
    }
    .glowing-monogram {
      filter: drop-shadow(0 0 12px rgba(255, 248, 247, 0.3));
    }
    @keyframes fadeIn {
      from { opacity: 0; transform: translateY(-20px); }
      to { opacity: 1; transform: translateY(0); }
    }
    @keyframes fadeInUp {
      from { opacity: 0; transform: translateY(20px); }
      to { opacity: 1; transform: translateY(0); }
    }
    .animate-fade-in-down { animation: fadeIn 0.8s ease-out forwards; }
    .animate-fade-in-up { animation: fadeInUp 1s ease-out 0.2s forwards; opacity: 0; }
  </style>
</head>
<body class="bg-background text-on-background font-body-md antialiased overflow-x-hidden">
<!-- Main Immersive Container -->
<main class="heritage-bg min-h-screen flex flex-col items-center justify-center px-margin-mobile md:px-margin-desktop relative z-10">
<!-- Top Branding Section -->
<div class="mb-stack-lg flex flex-col items-center animate-fade-in-down">
<div class="w-20 h-20 mb-stack-md">
<img alt="Occasi Monogram" class="w-full h-full object-contain glowing-monogram" src="https://lh3.googleusercontent.com/aida-public/AB6AXuDu9ZLSPg-xA4piB93Wym2XfMxi2De2RmozBoeOuZJrGOsxZmZBKZ4LYJtjdbQtIeT8HRj36RRc_FpcEJzQ7dv5BzoAIo7Uro-MCyjxiYksL7AXYzpp_-WQ1IeSWAuug2YvP7SVHh5vwFGyk8OmpVq_PUFE7XA6qjqf6nG3fZXuvp7HjTtXw9XItEP26U4iQVj3rH1EIbpgEPmNa1F9fUE88KuGo125zlCp4hOpe9h3mvTgQmQ0r_vQOripab0fBzkhP1170Wq1LaE"/>
</div>
<h1 class="font-headline-lg-mobile text-headline-lg-mobile md:font-headline-lg md:text-headline-lg text-warm-rose tracking-tight text-center">
        Reset Password
      </h1>
<p class="font-body-md text-body-md text-warm-rose/90 text-center max-w-[280px] mt-2 leading-relaxed">
        Enter your email to receive a password reset OTP
      </p>
</div>
<!-- Form Section -->
<div class="w-full max-w-sm space-y-stack-md animate-fade-in-up z-20">
<!-- Email Field Container -->
<div class="relative group">
<label class="sr-only" for="email">Email Address</label>
<div class="glass-input flex items-center px-4 py-4 rounded-xl shadow-sm">
<span aria-hidden="true" class="material-symbols-outlined text-warm-rose/60 mr-3">mail</span>
<input class="bg-transparent border-none focus:ring-0 w-full font-body-md placeholder:text-warm-rose/40 text-warm-rose" id="email" name="email" placeholder="Email" required="" type="email"/>
</div>
<span class="text-error-red text-label-sm mt-1 px-1 hidden" id="email-error">Please enter a valid email address.</span>
</div>
<!-- Action Button -->
<button class="w-full py-4 bg-berry-red text-white font-title-md text-title-md rounded-xl shadow-xl hover:brightness-110 active:scale-[0.98] transition-all duration-200 border border-white/10" onclick="handleSendOTP()">
        Send OTP
      </button>
<!-- Navigation Link -->
<div class="text-center pt-4">
<a class="inline-flex items-center text-warm-rose font-label-md text-label-md hover:opacity-80 transition-all group" href="#">
<span class="material-symbols-outlined text-[18px] mr-1 group-hover:-translate-x-1 transition-transform">arrow_back</span>
          Back to Login
        </a>
</div>
</div>
<!-- Footer Decoration -->
<div class="absolute bottom-8 left-0 right-0 flex justify-center opacity-30 pointer-events-none">
<div class="w-32 h-[1px] bg-gradient-to-r from-transparent via-warm-rose to-transparent"></div>
</div>
</main>
<!-- Notification Toast -->
<div class="fixed bottom-10 left-1/2 -translate-x-1/2 translate-y-20 opacity-0 bg-warm-rose text-primary px-6 py-3 rounded-full shadow-2xl transition-all duration-500 z-[100] flex items-center" id="toast">
<span class="material-symbols-outlined mr-2 text-primary">check_circle</span>
<span class="font-label-md" id="toast-message">OTP Sent successfully!</span>
</div>
<script>
    function handleSendOTP() {
      const emailInput = document.getElementById('email');
      const toast = document.getElementById('toast');
      const toastMsg = document.getElementById('toast-message');
      
      if (emailInput.value && emailInput.checkValidity()) {
        toastMsg.innerText = "Processing request...";
        toast.classList.remove('translate-y-20', 'opacity-0');
        
        setTimeout(() => {
          toastMsg.innerText = "OTP has been sent to your email";
          setTimeout(() => {
            toast.classList.add('translate-y-20', 'opacity-0');
          }, 3000);
        }, 1000);
      } else {
        emailInput.parentElement.classList.add('border-error');
        document.getElementById('email-error').classList.remove('hidden');
        
        setTimeout(() => {
          emailInput.parentElement.classList.remove('border-error');
          document.getElementById('email-error').classList.add('hidden');
        }, 3000);
      }
    }
  </script>
</body></html>
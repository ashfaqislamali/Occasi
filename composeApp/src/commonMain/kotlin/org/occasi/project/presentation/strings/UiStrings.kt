package org.occasi.project.presentation.strings

/**
 * Centralized UI text constants for all Compose screens.
 * Organized by screen/feature area with nested objects.
 * Format functions handle dynamic content.
 */
object UiStrings {

    object Login {
        const val APP_NAME = "Occasi"
        const val APP_TAGLINE = "Artful Mehndi & Invitations\nfor Every Occasion."
        const val LOG_IN_SIGN_UP = "Log In / Sign Up"
        const val PHONE_LABEL = "Phone Number"
        const val CONTINUE = "Continue"
        const val OR = "  OR  "
        const val SIGN_IN_WITH_GOOGLE = "Sign In With Google"
        const val CONTINUE_AS_ARTIST = "Continue as Artist"
        const val DISMISS = "Dismiss"
        const val GOOGLE_ICON = "Google Icon"
    }

    object ArtistLogin {
        const val TITLE = "Artist Login"
        const val SUBTITLE = "Sign in to manage your bookings\nand portfolio"
        const val EMAIL_PLACEHOLDER = "Email"
        const val PASSWORD_PLACEHOLDER = "Password"
        const val LOGIN_BUTTON = "Login"
        const val FORGOT_PASSWORD = "Forgot Password?"
        const val REGISTER_LINK = "New Artist? Register here"
    }

    object ForgotPassword {
        const val TITLE = "Reset Password"
        const val SUBTITLE_EMAIL = "Enter your email to receive\na password reset OTP"
        const val SUBTITLE_NEW_PASSWORD = "Enter your new password"
        const val SEND_OTP = "Send OTP"
        const val ENTER_OTP_PLACEHOLDER = "Enter OTP"
        const val RESEND_OTP = "Resend OTP"
        const val NEW_PASSWORD_PLACEHOLDER = "New Password"
        const val CONFIRM_PASSWORD_PLACEHOLDER = "Confirm Password"
        const val RESET_PASSWORD = "Reset Password"
        const val BACK_TO_LOGIN = "Back to Login"

        fun subtitleOtp(email: String) = "Enter the OTP sent to\n$email"
    }

    object Verification {
        const val TITLE = "Verify OTP"
        const val OTP_LABEL = "OTP Code"
        const val VERIFY = "Verify"
        const val RESEND_OTP = "Resend OTP"
        const val VERIFY_YOUR_ACCOUNT = "Verify Your Account"
        const val VERIFY_SUBTITLE = "Verify your email and phone number\nto complete registration"
        const val REVIEW_YOUR_DETAILS = "Review Your Details"
        const val PROFILE_PHOTO_UPLOADED = "Profile photo uploaded"
        const val NO_PROFILE_PHOTO = "No profile photo"
        const val CITY_LABEL = "City"
        const val PRICING_TIERS = "Pricing Tiers"
        const val SEND_OTP_TO_EMAIL = "Send OTP to Email"
        const val SEND_OTP_TO_PHONE = "Send OTP to Phone"
        const val VERIFY_EMAIL = "Verify Email"
        const val VERIFY_PHONE = "Verify Phone"
        const val RESEND = "Resend"
        const val FINISH = "Finish"
        const val ENTER_6_DIGIT_OTP = "Enter 6-digit OTP"
        const val EMAIL_OTP_LABEL = "Email OTP"
        const val PHONE_OTP_LABEL = "Phone OTP"
        const val EMAIL_VERIFIED = "Email verified"
        const val PHONE_VERIFIED = "Phone verified"
        const val EMAIL_VERIFIED_CHECK = "✓ Email verified"
        const val PHONE_VERIFIED_CHECK = "✓ Phone verified"
        const val VERIFY_EMAIL_SECTION = "Verify Email"
        const val VERIFY_PHONE_SECTION = "Verify Phone"
        const val REGISTER = "Register"
        const val RETRY = "Retry"
        const val BACK = "Back"
        const val VERIFIED = "Verified"
        const val SENT = "Sent"
        const val CONFIRM = "Confirm"

        // Registration phases
        const val REGISTERING = "Registering your account..."
        const val UPLOADING_PORTFOLIO = "Uploading portfolio images..."
        const val ASSOCIATING_PORTFOLIO = "Saving portfolio..."
        const val COMPLETE = "Complete!"

        fun otpSentTo(phone: String) = "Enter the 6-digit code sent to\n$phone"
        fun otpSentToEmail(email: String) = "An OTP has been sent to $email"
        fun otpSentToPhone(phone: String) = "We'll send an OTP to $phone"
        fun emailLabel(email: String) = "Email: $email"
        fun phoneLabel(phone: String) = "Phone: $phone"
    }

    object Onboarding {
        // Step 1
        const val YOUR_INFORMATION = "Your Information"
        const val FILL_IN_YOUR_DETAILS = "Fill in your details to get started"
        const val FULL_NAME = "Full Name *"
        const val EMAIL_ADDRESS = "Email Address *"
        const val PHONE_NUMBER = "Phone Number *"
        const val PASSWORD = "Password *"
        const val PASSWORD_PLACEHOLDER = "Min 8 characters"
        const val CONFIRM_PASSWORD = "Confirm Password *"
        const val CONFIRM_PASSWORD_PLACEHOLDER = "Re-enter password"
        const val OPTIONAL_INFORMATION = "Optional Information"
        const val CITY_LABEL = "City"
        const val PRICING_TIERS_LABEL = "Pricing Tiers (₹)"
        const val PRICING_DESCRIPTION = "Set your rate for each complexity level"
        const val SIMPLE_LABEL = "Simple (₹)"
        const val MID_LABEL = "Mid (₹)"
        const val COMPLEX_LABEL = "Complex (₹)"
        const val BRIDAL_LABEL = "Bridal (₹)"
        const val NEXT = "Next"

        // Step 2
        const val UPLOAD_PORTFOLIO_IMAGES = "Upload Portfolio Images"
        const val SHOWCASE_YOUR_BEST_WORK = "Showcase your best henna work"
        const val ADD_PHOTOS_HINT = "Add photos of your past henna work (minimum 1)"
        const val SELECT_FROM_GALLERY = "Select from Gallery"
        const val BACK = "Back"

        // Step 3
        const val VERIFY = "Verify"
        const val VERIFY_SUBTITLE = "Verify your email and phone to complete registration"

        // Combined screen
        const val ARTIST_PROFILE_SETUP = "Artist Profile Setup"
        const val COMPLETE_YOUR_PROFILE = "Complete your profile to start showcasing your art"
        const val CONTINUE = "Continue"
        const val LOCATION = "Location"
        const val ENTER_YOUR_CITY = "Enter your city"
        const val TAP_TO_UPLOAD_PROFILE_PHOTO = "Tap to upload profile photo"
        const val ENTER_PASSWORD = "Enter password (min 8 characters)"
        const val PERSONAL_INFORMATION = "Personal Information"
        const val PORTFOLIO_IMAGES = "Portfolio Images"
        const val PRICING_TIERS = "Pricing Tiers"
        const val ADD = "Add"
        const val PASSWORD_LABEL = "Password"
        const val CONFIRM_PASSWORD_LABEL = "Confirm Password"

        fun imageCount(current: Int, max: Int) = "$current/$max images"
        fun maxImagesReached(max: Int) = "Maximum $max images reached"
    }

    object ArtistProfile {
        const val TITLE = "ARTIST PROFILE"
        const val CONTACT = "CONTACT"
        const val PORTFOLIO = "PORTFOLIO"
        const val COVER_IMAGE = "COVER IMAGE"
        const val STARTING_PRICE = "STARTING PRICE"
        const val STARTING_FROM = "Starting from"
        const val NOT_SET = "Not set"
        const val NO_PORTFOLIO_IMAGES = "No portfolio images yet"
        const val ADD_COVER_IMAGE = "Add Cover Image"
        const val TAP_TO_ADD_PORTFOLIO = "Tap + to add portfolio images"
        const val UPLOADING = "Uploading..."
        const val TRY_AGAIN = "Try Again"
        const val RETRY = "Retry"
        const val EDIT_PRICING = "Edit Pricing"
        const val PRICING_DESCRIPTION = "Set your rate for each complexity level (₹)"
        const val UPDATE = "Update"
        const val MUST_BE_POSITIVE_NUMBER = "Must be a positive number"

        // Contact labels
        const val NAME_LABEL = "NAME"
        const val EMAIL_LABEL = "EMAIL"
        const val PHONE_LABEL = "PHONE"
        const val CITY_LABEL = "CITY"
        const val RATING_LABEL = "RATING"
        const val REVIEWS_LABEL = "REVIEWS"
        const val STARTING_LABEL = "STARTING"

        // Content descriptions
        const val BACK_CONTENT_DESCRIPTION = "Back"
        const val LOGOUT_CONTENT_DESCRIPTION = "Logout"
        const val COVER_IMAGE_CONTENT_DESCRIPTION = "Cover image"
        const val ADD_COVER_IMAGE_CONTENT_DESCRIPTION = "Add cover image"
        const val PORTFOLIO_IMAGE_CONTENT_DESCRIPTION = "Portfolio image"
        const val ADD_PORTFOLIO_IMAGE_CONTENT_DESCRIPTION = "Add portfolio image"
        const val EDIT_PRICING_CONTENT_DESCRIPTION = "Edit pricing"
        const val PROFILE_PHOTO_CONTENT_DESCRIPTION = "Profile photo"
        const val UPLOAD_PROFILE_PHOTO_CONTENT_DESCRIPTION = "Upload profile photo"
    }

    object ArtistDashboard {
        const val GOOD_MORNING = "GOOD MORNING"
        const val GOOD_AFTERNOON = "GOOD AFTERNOON"
        const val GOOD_EVENING = "GOOD EVENING"
        const val ARTIST_DEFAULT = "Artist"
        const val USER_VIEW = "USER VIEW"
        const val TODAY = "TODAY"
        const val UPCOMING = "UPCOMING"
        const val COMPLETED = "COMPLETED"
        const val TODAYS_TAB = "TODAY'S"
        const val UPCOMING_TAB = "UPCOMING"
        const val COMPLETED_TAB = "COMPLETED"
        const val NO_ADDRESS = "No address"

        fun noBookings(tabTitle: String) = "No ${tabTitle.lowercase()} bookings"
    }

    object Dialogs {
        // Logout dialog
        const val LOGOUT_TITLE = "Logout"
        const val LOGOUT_MESSAGE = "Are you sure you want to logout? You will need to sign in again."
        const val LOGOUT_CONFIRM = "Logout"
        const val CANCEL = "Cancel"

        // Switch to user dialog
        const val SWITCH_TO_USER_TITLE = "Switch to User"
        const val SWITCH_TO_USER_MESSAGE = "Are you sure you want to switch to user view? You will be logged out of the artist dashboard."
        const val SWITCH_CONFIRM = "Switch"

        // Cover image dialog
        const val COVER_IMAGE_TITLE = "Cover Image"
        const val COVER_IMAGE_MESSAGE = "What would you like to do?"
        const val EDIT_COVER_IMAGE = "Edit Cover Image"
        const val VIEW_COVER_IMAGE = "View Cover Image"

        // Cancel booking dialog
        const val CANCEL_BOOKING_TITLE = "Cancel Booking"
        const val CANCEL_BOOKING_MESSAGE = "Are you sure you want to cancel this booking?"
        const val CONFIRM_CANCEL = "Confirm Cancel"
        const val KEEP_BOOKING = "Keep Booking"
        const val CANCELLATION_REASON = "Customer requested cancellation"

        // Select time dialog
        const val SELECT_TIME = "Select Time"
        const val OK = "OK"
    }

    object Booking {
        // Status labels
        const val STATUS_PENDING = "Pending"
        const val STATUS_CONFIRMED = "Confirmed"
        const val STATUS_IN_PROGRESS = "In Progress"
        const val STATUS_COMPLETED = "Completed"
        const val STATUS_CANCELLED = "Cancelled"

        // Booking details screen
        const val BOOKING_DETAILS = "Booking Details"
        const val PAYMENT_DETAILS = "Payment Details"
        const val CANCELLATION_DETAILS = "Cancellation Details"
        const val CANCEL_BOOKING = "Cancel Booking"
        const val SCHEDULED = "Scheduled"
        const val ADDRESS = "Address"
        const val PRICE_LABEL = "Price"
        const val PAYMENT_STATUS = "Payment Status"
        const val PAYMENT_METHOD = "Payment Method"

        // Booking flow screen
        const val NEXT = "Next"
        const val COMPLETE_BOOKING = "Complete Booking"
        const val DATE_OF_SERVICE = "Date of Service"
        const val USER_DETAILS = "User Details"
        const val NAME_LABEL = "Name"
        const val PHONE_NUMBER_LABEL = "Phone Number"
        const val EMAIL_ADDRESS_LABEL = "Email Address"
        const val ADDRESS_LABEL = "Address"
        const val PAYMENT_MODE = "Payment Mode"
        const val PAY_ONLINE = "Pay Online"
        const val PAY_AFTER_SERVICE = "Pay After Service"

        // Booking creation
        const val SELECT_DATE_TIME = "Select Date & Time"
        const val YOUR_DETAILS = "Your Details"
        const val CONFIRM_BOOKING = "Confirm Booking"
        const val WHEN_APPOINTMENT = "When would you like your appointment?"
        const val DATE_LABEL = "Date"
        const val TAP_TO_SELECT_DATE = "Tap to select date"
        const val TIME_LABEL = "Time"
        const val TAP_TO_SELECT_TIME = "Tap to select time"
        const val TELL_US_ABOUT_YOURSELF = "Tell us about yourself"
        const val FULL_NAME = "Full Name"
        const val PHONE_NUMBER = "Phone Number"
        const val EMAIL_OPTIONAL = "Email (optional)"
        const val SERVICE_ADDRESS = "Service Address"
        const val BOOKING_SUMMARY = "Booking Summary"
        const val PAYMENT_METHOD_LABEL = "Payment Method"
        const val PAY_ONLINE_DESC = "Pay securely via Razorpay"
        const val PAY_AFTER_SERVICE_DESC = "Pay the artist after the session"
        const val TOTAL = "Total"
        const val CREATING_BOOKING = "Creating your booking..."
        const val BOOKING_CONFIRMED = "Booking Confirmed!"
        const val VIEW_DESIGN = "View Design"
        const val VIEW_ARTIST_PROFILE = "View Artist Profile"

        // Step labels
        const val STEP_DATE_TIME = "Date/Time"
        const val STEP_DETAILS = "Details"
        const val STEP_CONFIRM = "Confirm"

        // Booking confirmation
        const val BOOKING_CONFIRMATION = "Booking Confirmation"
        const val BACK_TO_HOME = "Back to Home"
        const val DESIGN_LABEL = "Design"
        const val ARTIST_LABEL = "Artist"
        const val DATE_AND_TIME = "Date & Time"
        const val PAYMENT_LABEL = "Payment"
        const val AMOUNT_LABEL = "Amount"
        const val STATUS_LABEL = "Status"
        const val FAILED_TO_LOAD_BOOKING = "Failed to load booking"

        // Info card
        const val TIME_INFO = "The time you select is an approximate arrival time. Your Henna artist may arrive a few minutes earlier or later depending on the day's schedule. Thank you for your understanding!"

        fun refundEstimate(price: Int) = "Refund estimate: Based on cancellation policy, you may receive up to ₹$price refund depending on how far in advance you cancel."
        fun reasonLabel(reason: String) = "Reason: $reason"
        fun refundAmount(amount: Int) = "Refund Amount: ₹$amount"
        fun bookingId(id: Long) = "Booking ID: #$id"
        fun byArtist(name: String) = "by $name"
        fun artistLabel(name: String) = "Artist: $name"
        fun dateLabel(date: String) = "Date: $date"
        fun priceFormatted(price: Int) = "₹$price"
    }

    object Home {
        const val APP_NAME = "Occasi"
        const val APP_TAGLINE = "Artful Mehndi & Invitations for Every Occasion"
        const val YOUR_LOCATION = "Your Location"
        const val TOP_ARTISTS = "✨ Top Artists"
        const val TOP_ARTISTS_SUBTITLE = "Verified and highly rated professionals"
        const val BROWSE_ALL_ARTISTS = "Browse All Artists"
        const val POPULAR_DESIGNS = "🎨 Popular Designs"
        const val POPULAR_DESIGNS_SUBTITLE = "Browse our curated collection"
        const val BROWSE_ALL_DESIGNS = "Browse All Designs"
        const val INVITATION_CARDS = "💌 Invitation Cards"
        const val INVITATION_CARDS_SUBTITLE = "Beautiful cards for every occasion"
        const val RETRY = "Retry"
        const val PROFILE_CONTENT_DESCRIPTION = "Profile"
    }

    object Favourites {
        const val TITLE = "Saved"
        const val NO_SAVED_ITEMS = "No saved items yet"
        const val BROWSE_AND_SAVE = "Browse and save items you love"
        const val HENNA_ARTISTS = "Henna Artists"
        const val HENNA_DESIGNS = "Henna Designs"
        const val INVITATION_CARDS = "Invitation Cards"
        const val UNLIKE_CONTENT_DESCRIPTION = "Unlike"
        const val BACK_CONTENT_DESCRIPTION = "Back"
    }

    object Profile {
        const val TITLE = "Profile"
        const val MY_BOOKINGS = "My Bookings"
        const val SAVED = "Saved"
        const val LOGOUT = "Logout"
        const val EDIT_PROFILE = "Edit Profile"
        const val NAME_LABEL = "Name"
        const val MOBILE_NUMBER_LABEL = "Mobile Number"
        const val EMAIL_LABEL = "Email"
        const val TEN_DIGIT_NUMBER = "10-digit number"
        const val ENTER_YOUR_EMAIL = "Enter your email"
        const val SAVE = "Save"
        const val VIEW_PROFILE_DETAILS = "View profile details"
    }

    object MyBookings {
        const val TITLE = "My Bookings"
        const val NO_BOOKINGS_YET = "No bookings yet"
        const val BROWSE_DESIGNS_HINT = "Browse designs and book your first service"
        const val BROWSE_DESIGNS = "Browse Designs"
        const val RETRY = "Retry"
        const val LOADING_ORDERS = "Loading your orders..."
        const val CREATING_ORDER = "Creating your order..."
        const val LOADING_ORDER_DETAILS = "Loading order details..."
    }

    object Review {
        const val TITLE = "Write a Review"
        const val OVERALL_RATING = "Overall Rating *"
        const val CATEGORY_RATINGS = "Category Ratings (Optional)"
        const val DESIGN_ACCURACY = "Design Accuracy"
        const val PRINT_QUALITY = "Print Quality"
        const val PAPER_FEEL = "Paper Feel"
        const val PACKAGING = "Packaging"
        const val WRITTEN_REVIEW = "Written Review (Optional)"
        const val SHARE_YOUR_EXPERIENCE = "Share your experience..."
        const val ADD_PHOTOS = "Add Photos (Optional)"
        const val PHOTO_UPLOAD_COMING_SOON = "Photo upload coming soon"
        const val SUBMIT_REVIEW = "Submit Review"
        const val SUBMITTING_REVIEW = "Submitting your review..."
        const val REVIEW_SUBMITTED = "Review Submitted!"
        const val THANK_YOU_FEEDBACK = "Thank you for your feedback"
        const val DONE = "Done"
        const val ADD_PHOTOS_CONTENT_DESCRIPTION = "Add photos"
        const val BACK_CONTENT_DESCRIPTION = "Back"
    }

    object Components {
        // OfflineBanner
        const val OFFLINE_MESSAGE = "You're offline. Showing cached data."
        const val OFFLINE_CONTENT_DESCRIPTION = "Offline"

        // ErrorStateView
        const val RETRY = "Retry"
        const val ERROR_CONTENT_DESCRIPTION = "Error"

        // ImageUploadHint
        const val IMAGE_UPLOAD_HINT = "Supported: JPEG, PNG, WebP • Max 5 MB per image"

        // BookingStatusIndicator - content description already in Booking
        // SearchBar
        const val SEARCH_PLACEHOLDER = "Search..."
        const val SEARCH_CONTENT_DESCRIPTION = "Search"
        const val CLEAR_SEARCH_CONTENT_DESCRIPTION = "Clear search"

        // Common content descriptions
        const val BACK_CONTENT_DESCRIPTION = "Back"
        const val SELECTED_CONTENT_DESCRIPTION = "Selected"
        const val SUCCESS_CONTENT_DESCRIPTION = "Success"
        const val BOOKING_CONFIRMED_CONTENT_DESCRIPTION = "Booking confirmed"
        const val REMOVE_IMAGE_CONTENT_DESCRIPTION = "Remove image"
        const val CLOSE_CONTENT_DESCRIPTION = "Close"
        const val FULL_SCREEN_IMAGE_CONTENT_DESCRIPTION = "Full screen image"
    }

    object Navigation {
        const val HOME = "Home"
        const val MY_BOOKINGS = "My Bookings"
        const val PROFILE = "Profile"
    }

    // Format functions for dynamic content
    fun imageCount(current: Int, max: Int) = "$current/$max images"
    fun resendCountdown(seconds: Int) = "Resend in ${seconds}s"
    fun priceFormatted(price: Int) = "₹$price"
    fun bookingId(id: Long) = "Booking ID: #$id"
    fun byArtist(name: String) = "by $name"
    fun portfolioCount(current: Int, max: Int) = "$current/$max"
    fun starContentDescription(index: Int) = "Star $index"
    fun stepCompleted(step: Int) = "Step $step completed"

    object CardOrder {
        const val REVIEW_ORDER = "Review Order"
        const val YOUR_DETAILS = "Your Details"
        const val PAYMENT = "Payment"
        const val CONTINUE = "Continue"
        const val PROCEED_TO_PAYMENT = "Proceed to Payment"
        const val PLACE_SAMPLE_ORDER = "Place Sample Order"
        const val SAMPLE_ORDER = "Sample Order"
        const val BULK_ORDER = "Bulk Order"
        const val QUANTITY = "Quantity"
        const val ENTER_QUANTITY = "Enter Quantity"
        const val CARD_SIZE = "Card Size"
        const val ORDER_SUMMARY = "Order Summary"
        const val TOTAL = "Total"
        const val PAYMENT_METHOD = "Payment Method"
        const val PAY_ONLINE = "Pay Online"
        const val PAY_AFTER_DELIVERY = "Pay After Delivery"
        const val REVIEW_YOUR_DETAILS = "Review your details"
        const val FULL_NAME = "Full Name"
        const val FROM_YOUR_ACCOUNT = "From your account"
        const val PHONE_NUMBER = "Phone Number"
        const val EMAIL_ADDRESS = "Email Address"
        const val DELIVERY_ADDRESS = "Delivery Address"
        const val VERIFY = "Verify"
        const val SENT = "Sent"
        const val CONFIRM = "Confirm"
        const val SIX_DIGIT_OTP = "6-digit OTP"
        const val SAMPLE_ORDERED = "Sample Ordered!"
        const val ORDER_PLACED = "Order Placed!"
        const val VIEW_ORDER = "View Order"
        const val DONE = "Done"
        const val ORDER_THIS_CARD = "Order This Card"
        const val ORDER_SAMPLE = "Order Sample"
        const val SAMPLE_ORDERED_BADGE = "Sample Ordered"

        fun perCard(price: Int) = "₹$price per card"
        fun placeOrderWithPrice(price: Int) = "Place Order — ₹$price"
        fun minimumOrder(qty: Int) = "Minimum order: $qty cards"
        fun orderId(id: Long) = "Order ID: #$id"
    }

    object OrderDetail {
        const val TITLE = "Order Details"
        const val ORDER_INFORMATION = "Order Information"
        const val DELIVERY_ADDRESS = "Delivery Address"
        const val ORDER_STATUS = "Order Status"
        const val CANCEL_ORDER = "Cancel Order"
        const val CANCELLED = "Cancelled"

        fun orderNumber(id: Long) = "Order #$id"
    }

    object OrderHistory {
        const val TITLE = "My Card Orders"
        const val NO_ORDERS_YET = "No orders yet"
        const val ORDERS_WILL_APPEAR = "Your card orders will appear here"
        const val SAMPLE = "Sample"
        const val BULK = "Bulk"

        fun quantity(qty: Int) = "Qty: $qty"
    }

    object Invitation {
        const val TITLE = "Invitation Cards"
        const val LOADING_CARDS = "Loading cards..."
        const val SEARCH_CARDS = "Search cards..."
        const val NO_RESULTS_FOUND = "No results found"
        const val NO_REVIEWS_YET = "No reviews yet. Be the first to review!"
        const val WRITE_A_REVIEW = "Write a Review"
        const val CUSTOMER_REVIEWS = "Customer Reviews"
        const val CUSTOMER_PHOTOS = "Customer Photos"
        const val SHARED_BY_CUSTOMERS = "(Shared by our customers)"
        const val CARD_SPECIFICATIONS = "Card Specifications"
        const val CARDS_IN_SIMILAR_PRICE = "Cards in Similar Price Range"
        const val NO_SIMILAR_CARDS = "No similar cards found"
        const val SAME_DAY_DELIVERY = "Same-day delivery for samples"
        const val DELIVERY_7_10_DAYS = "Delivery in 7-10 days"
        const val FREE_SHIPPING = "Free shipping"
        const val NO_RATINGS_YET = "No ratings yet"
        const val REVIEW_PHOTO = "Review photo"

        fun ordered(count: Int) = "$count ordered"
        fun reviewCount(count: Int, rating: Double) = "$rating"
        fun reviewLabel(count: Int) = if (count == 1) "review" else "reviews"
    }

    object Designs {
        const val ALL_DESIGNS = "All Designs"
        const val CHOOSE_YOUR_DESIGN = "Choose Your Design"
        const val LOADING_DESIGNS = "Loading designs..."
        const val SEARCH_DESIGNS = "Search designs..."
        const val NO_RESULTS_FOUND = "No results found"
        const val DESIGN_DETAILS = "Design Details"
        const val REAL_IMAGES = "Real Images"
        const val SHARED_BY_CUSTOMERS = "(Shared by our customers)"
        const val ARTISTS_WHO_CREATE = "Artists Who Create This Design"
        const val NO_ARTISTS_AVAILABLE = "No artists available for this design"
        const val VIEW_ALL_ARTISTS = "View All Artists"
        const val SIMILAR_DESIGNS = "Similar Designs"
        const val NO_SIMILAR_DESIGNS = "No similar designs found"
        const val BOOK_THIS_DESIGN = "Book This Design"
        const val NO_ARTISTS_FOR_COMPLEXITY = "No artists available for this complexity"

        fun likes(count: String) = "$count likes"
        fun bookings(count: Int) = "$count bookings"
    }

    object Henna {
        const val HENNA_ARTISTS = "Henna Artists"
        const val CHOOSE_YOUR_ARTIST = "Choose Your Artist"
        const val TOP_RATED = "Top-rated in Mumbai"
        const val NO_ARTISTS_YET = "No artists yet"
        const val ARTISTS_WILL_APPEAR = "Artists will appear here once they register through the onboarding flow."
        const val POPULAR = "Popular"
        const val PRICING = "Pricing"
        const val CUSTOMER_REVIEWS = "Customer Reviews"
        const val VIEW_ALL_REVIEWS = "View All Reviews"
        const val VIEW_ALL = "View All"
        const val BROWSE_OTHER_ARTISTS = "Browse Other Artists in similar prices"
        const val NO_SIMILAR_ARTISTS = "No similar artists found"
        const val BOOK_APPOINTMENT = "Book Appointment"
        const val NO_DESIGNS_FOR_COMPLEXITIES = "No designs available for this artist's offered complexities"

        fun workDoneBy(name: String) = "Work done by $name"
    }

    object Splash {
        const val APP_NAME = "Occasi"
        const val APP_TAGLINE = "Artful Mehndi & Invitations\nfor Every Occasion."
    }
}

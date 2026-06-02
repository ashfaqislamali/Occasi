package org.occasi.project.data.local

/**
 * Static list of major Indian cities for artist onboarding city selection.
 * Bundled in-app to avoid API dependency. Sorted alphabetically.
 */
object IndianCities {
    val list: List<String> = listOf(
        "Agra", "Ahmedabad", "Ajmer", "Aligarh", "Allahabad", "Amritsar",
        "Aurangabad", "Bangalore", "Bareilly", "Bhopal", "Bhubaneswar",
        "Bikaner", "Chandigarh", "Chennai", "Coimbatore", "Cuttack",
        "Dehradun", "Delhi", "Dhanbad", "Durgapur", "Faridabad",
        "Ghaziabad", "Gorakhpur", "Gurgaon", "Guwahati", "Gwalior",
        "Howrah", "Hubli", "Hyderabad", "Indore", "Jabalpur", "Jaipur",
        "Jalandhar", "Jammu", "Jamshedpur", "Jodhpur", "Kanpur", "Kochi",
        "Kolhapur", "Kolkata", "Kota", "Kozhikode", "Lucknow", "Ludhiana",
        "Madurai", "Mangalore", "Meerut", "Mumbai", "Mysore", "Nagpur",
        "Nanded", "Nashik", "Navi Mumbai", "Noida", "Patna", "Pune",
        "Raipur", "Rajkot", "Ranchi", "Salem", "Siliguri", "Solapur",
        "Srinagar", "Surat", "Thane", "Thiruvananthapuram", "Tiruchirappalli",
        "Tirupati", "Udaipur", "Ujjain", "Vadodara", "Varanasi",
        "Vijayawada", "Visakhapatnam", "Warangal"
    )

    /**
     * Filters cities matching the query (case-insensitive prefix match).
     */
    fun search(query: String): List<String> {
        if (query.isBlank()) return list
        return list.filter { it.startsWith(query.trim(), ignoreCase = true) }
    }
}

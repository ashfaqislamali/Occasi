package org.occasi.project.presentation.designs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.occasi.project.domain.model.Category
import org.occasi.project.domain.model.Complexity
import org.occasi.project.domain.model.HennaDesign
import org.occasi.project.domain.usecase.GetHennaDesignsUseCase

class HennaDesignsViewModel(
    private val getHennaDesignsUseCase: GetHennaDesignsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<HennaDesignsUiState>(HennaDesignsUiState.Loading)
    val uiState: StateFlow<HennaDesignsUiState> = _uiState.asStateFlow()

    private var cachedDesigns: List<HennaDesign> = emptyList()

    init {
        loadDesigns()
    }

    fun loadDesigns() {
        viewModelScope.launch {
            if (cachedDesigns.isEmpty()) {
                _uiState.value = HennaDesignsUiState.Loading
            }

            getHennaDesignsUseCase()
                .onSuccess { designs ->
                    cachedDesigns = designs
                    _uiState.value = HennaDesignsUiState.Success(designs)
                }
                .onFailure { error ->
                    _uiState.value = HennaDesignsUiState.Error(
                        error.message ?: "Failed to load designs"
                    )
                }
        }
    }

    fun retry() {
        loadDesigns()
    }

    /**
     * Groups designs by complexity level.
     * Returns sections for Simple, Mid, and Complex designs.
     */
    fun getDesignsByComplexity(designs: List<HennaDesign>): List<DesignSection> {
        return listOf(
            DesignSection("Quick & Simple", designs.filter { it.complexity == Complexity.SIMPLE }),
            DesignSection("Detailed Artistry", designs.filter { it.complexity == Complexity.MID }),
            DesignSection("Intricate Masterpieces", designs.filter { it.complexity == Complexity.COMPLEX })
        ).filter { it.designs.isNotEmpty() }
    }

    /**
     * Groups designs by category.
     * Returns sections for Bridal, Everyday (Party/Festival), Traditional, and Arabic/Fusion designs.
     */
    fun getDesignsByCategory(designs: List<HennaDesign>): List<DesignSection> {
        return listOf(
            DesignSection("Bridal Collection", designs.filter { it.category == Category.BRIDAL }),
            DesignSection("Everyday Elegance", designs.filter { it.category in listOf(Category.PARTY, Category.FESTIVAL) }),
            DesignSection("Traditional Favorites", designs.filter { it.category == Category.TRADITIONAL }),
            DesignSection("Arabic & Fusion", designs.filter { it.category in listOf(Category.ARABIC, Category.INDO_ARABIC) })
        ).filter { it.designs.isNotEmpty() }
    }

    /**
     * Groups designs by price range.
     * Returns sections for Budget (<500), Premium (500-1500), and Luxury (>1500) designs.
     */
    fun getDesignsByPriceRange(designs: List<HennaDesign>): List<DesignSection> {
        return listOf(
            DesignSection("Budget Friendly", designs.filter { it.price < 500 }),
            DesignSection("Premium Picks", designs.filter { it.price in 500..1500 }),
            DesignSection("Luxury Collection", designs.filter { it.price > 1500 })
        ).filter { it.designs.isNotEmpty() }
    }
}

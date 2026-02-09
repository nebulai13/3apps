package com.threeapps.backend.config

import org.koin.dsl.module
import com.threeapps.backend.services.scraping.*
import com.threeapps.backend.services.ai.*
import com.threeapps.backend.services.api.*
import com.threeapps.backend.repositories.*

fun configureKoin() = module {
    // Scrapers
    single { WillhabenScraper() }
    single { GeizhalsScaper() }
    single { IdealoScraper() }
    single { RefurbedScraper() }
    single { EbayScraper() }
    single { BillaScraper() }
    single { SparScraper() }
    single { HoferScraper() }
    single { LidlScraper() }

    // API Services
    single { AmazonApiService() }
    single { GooglePlacesService() }

    // AI Services
    single { PerplexityClient() }
    single { GeminiClient() }
    single { AIService(get(), get()) }
    single { QueryProcessor(get()) }

    // Repositories
    single { UserRepository() }
    single { ProductRepository() }
    single { GroceryRepository() }
    single { LocationRepository() }

    // Aggregated Services
    single {
        ScrapingService(
            willhaben = get(),
            geizhals = get(),
            idealo = get(),
            refurbed = get(),
            ebay = get(),
            amazon = get()
        )
    }
    single {
        GroceryScrapingService(
            billa = get(),
            spar = get(),
            hofer = get(),
            lidl = get()
        )
    }
}

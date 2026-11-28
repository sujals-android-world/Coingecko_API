# Crypto Paper Trading App

A cryptocurrency paper-trading Android app built with Kotlin and Jetpack Compose. Prices are real and live (CoinGecko API), but the money is virtual. Practice buying and selling crypto, track your portfolio, analyze real-time profit & loss, and manage a watchlist without risking a rupee.

⚠️ Educational project. All balances are virtual and no real trades happen. Not affiliated with CoinGecko.

## 🆕 What's New in v1.1.0

- Complete Buy & Sell Engine: Full buy and sell execution at live market prices with MAX quick-fill and over-buy/over-sell validation guards.
- Realized & Unrealized PnL Tracking: Average-cost realized gain/loss badges on individual SELL transactions plus live market PnL on the portfolio summary.
- Interactive Holdings Donut Chart: Real-time asset allocation chart displaying active coin distribution and per-coin gain/loss breakdown.
- Full Transaction History & Filters: Dedicated history screen with ALL, BUY, and SELL filter chips and instant coin search.
- Coin Detail Lookup Fix: Resolved coin ID filtering so selecting any coin from the market loads its exact live data.

---

## 📸 Screenshots

| Market | Coin Detail | Portfolio | Watchlist |
|:---:|:---:|:---:|:---:|
| ![Market](docs/screenshots/market.jpeg) | ![Detail](docs/screenshots/detail.jpeg) | ![Portfolio](docs/screenshots/portfolio.jpeg) | ![Watchlist](docs/screenshots/watchlist.jpeg) |

---

## 🎥 Demo


https://github.com/user-attachments/assets/5a718b86-6cc9-47a3-88a2-75eaa2c32fa8


## ✨ Features

### ✅ Working

- Live market data from the CoinGecko API (real-time prices & search)
- Coin list and coin detail screens with 24h market statistics
- Create account with a starting virtual balance of your choice
- Edit profile details and add virtual money to your balance directly
- Buy & Sell crypto at real-time prices with MAX button and balance/holding validation
- Real-time Profit & Loss (PnL) tracking (unrealized portfolio returns + average-cost realized gain/loss per sale)
- Interactive Donut Chart showing live asset allocation across active holdings
- Full Transaction History with ALL / BUY / SELL filters and coin search
- Watchlist with swipe gestures: swipe to add a coin from the market list, swipe to remove it from the watchlist
- Data persisted locally across three separate Room databases (user, crypto, transactions)

## 🧭 App Structure

Bottom navigation with 4 tabs:

| Tab | Purpose |
|---|---|
| Market | Live coin list, search, swipe to watchlist, open coin detail |
| Portfolio | Account balance, live PnL summary, holdings donut chart, recent & full transactions |
| Watchlist | Your saved coins (swipe to remove) |
| Settings | Profile management and app settings |

Navigation is nested: a root NavHost (main screen, coin detail, full transactions, profile) with an inner NavController for the bottom tabs, so the bottom bar hides on detail screens.

## 🏗️ Architecture

MVVM + Clean Architecture, split into three layers:

```
app/
├── data/            # Retrofit API, DTOs, Room (3 databases), repository implementations
├── domain/          # Models, repository interfaces, use cases
└── presentation/    # Compose screens, ViewModels, navigation, theme
```

- UseCases return Result<Unit>, with input validation inside the domain layer
- Reactive state flows from Room / API through Flow and StateFlow into Compose

## 🛠️ Tech Stack

| Area | Tech |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM, Clean Architecture |
| Dependency Injection | Hilt |
| Networking | Retrofit, CoinGecko API |
| Local Storage | Room (3 databases), DataStore Preferences |
| Async | Coroutines, Flow, StateFlow |
| Navigation | Navigation Compose (nested) |

## 🚀 Getting Started

1. Clone the repo
   ```bash
   git clone https://github.com/sujals-android-world/Coingecko_API.git
   ```
2. Open in **Android Studio** and let Gradle sync
3. Run on an emulator or a real device

> If you use a CoinGecko API key, add it to `local.properties` and never commit it.

### 📦 Download APK
Get the latest APK from the [**Releases**](../../releases) section.

---

## 🔮 Roadmap

- [ ] Historical price line charts on coin detail screen
- [ ] Background price alerts using WorkManager
- [ ] Unit tests for PnL calculation engine and repositories

## 👨‍💻 Author

Sujalbhai Popatbhai Android Developer (Kotlin, Jetpack Compose)

- GitHub: sujals-android-world
- LinkedIn: https://www.linkedin.com/in/sujal-bhatiya-691b89317/
- Email: sujalbhaibhatiya123@gmail.com

---

⭐ If you like this project, give it a star!

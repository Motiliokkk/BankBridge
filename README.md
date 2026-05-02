# BankBridge

A bridge plugin between **BankSystem Mod** (Forge/NeoForge) and **Vault/EssentialsX**.

Allows players to transfer money between the mod's bank account and the Essentials wallet.

## ✨ Commands

| Command | Description |
|---------|-------------|
| `/towallet <amount>` | Withdraw money from bank account to wallet |
| `/tobank <amount>` | Deposit money from wallet to bank account |

## ⚙️ Requirements

- **Server:** Spigot/Paper 1.20.4+ (with NeoForge support)
- **Plugins:** Vault, ProtocolLib, EssentialsX (or any Vault-compatible economy)
- **Mod:** BankSystem by KROIA

## 🔧 Installation

1. Compile the plugin: `mvn clean package`
2. Copy `BankBridge.jar` to the `plugins` folder
3. Restart the server

## 📄 License
MIT License — freely use, modify, and distribute.

## 📦 Building from source

```bash
git clone https://github.com/Motiliokkk/BankBridge.git
cd BankBridge
mvn clean package
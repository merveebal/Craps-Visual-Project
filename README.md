# Craps Olasılık ve Oyun Simülasyonu

Visual Programming dersi kapsamında geliştirilen, olasılık hesaplama ve durum yönetimi (state management) odaklı Craps zar oyunu simülasyonu. Oyundaki bakiye yapısı gerçek para içermez; kullanıcıların karar mekanizmasını ve kazanma serilerini takip etmek amacıyla sanal kredi/puan sistemi olarak kurgulanmıştır.

## Ekip ve Görev Dağılımı
- **1. Kişi:** Arayüz (UI / Swing)
- **2. Kişi:** Oyun Mantığı ve Kurallar (`Player.java`, `GameEngine.java`) — *Tamamlandı*
- **3. Kişi:** Animasyon ve İstatistik Paneli

## Mevcut Sınıflar ve Metotlar

### `Player.java`
Oyuncunun sanal kredi/puan bakiyesini ve o tur için belirlediği puanı yönetir.
- `placeBet(int amount)` — Girilen tur puanı geçerliyse ve bakiye yeterliyse `true` döner.
- `winBet()` / `loseBet()` — Tur sonucuna göre puanı bakiyeye ekler veya düşer.
- `getBalance()` / `getCurrentBet()` — Güncel sanal kredi ve aktif tur puanı bilgisini verir.

### `GameEngine.java`
Craps kurallarını, zar üretimini, hedef sayı olasılığını ve tur istatistiklerini yönetir.
- `rollDice()` — İki rastgele zar üretir (`int[]`).
- `checkResult(int die1, int die2)` — Atış sonucunu değerlendirip durum mesajı döner.
- `getPointProbability()` — Hedef sayıyı 7 gelmeden tutturma olasılığını (%) hesaplar.
- `resetGame()` — Yeni tur için oyun durumunu sıfırlar.
- `getTargetPoint()`, `isGameOver()` — Oyun durumu bilgileri.
- `getTotalRolls()`, `getWinCount()`, `getLoseCount()`, `getCurrentStreak()` — Oturum istatistikleri.
# Craps Olasılık ve Oyun Simülasyonu

Visual Programming dersi kapsamında geliştirilen; **olasılık hesaplama**, **durum yönetimi (state management)**, **grafik arayüz (Java Swing)** ve **veri görselleştirme** odaklı Craps zar oyunu simülasyonudur.

> **Akademik Not:** Uygulamadaki bakiye yapısı gerçek para içermez. Kullanıcıların karar mekanizmasını, risk yönetimini ve kazanma serilerini takip etmek amacıyla **sanal kredi/puan simülasyonu** olarak kurgulanmıştır.

---

## Ekip ve Görev Dağılımı

| Üye | Rol | Sorumlu Olduğu Dosyalar |
| :--- | :--- | :--- |
| **Samet Yiğit Coşkun** | Arayüz Tasarımı (UI / Swing) | `CrapsUI.java` |
| **Merve Nur Bal** | Oyun Mantığı, Kurallar ve Olasılık | `Player.java`, `GameEngine.java` |
| **Baharah Najefi** | Animasyon ve İstatistik Görselleştirme | `SumChartPanel.java`, `CrapsUI.java` (animasyon entegrasyonu) |

---

## Craps Oyun Kuralları ve Matematiksel Arka Plan

Oyun iki temel aşamadan oluşur:

1. **İlk Atış (Come-Out Roll):** İki zar atılır.
   * **7 veya 11** gelirse oyuncu **kazanır**.
   * **2, 3 veya 12** gelirse oyuncu **kaybeder**.
   * **4, 5, 6, 8, 9 veya 10** gelirse bu sayı **Hedef Sayı (Target Point)** olarak belirlenir ve ikinci aşamaya geçilir.

2. **Hedef Aşaması (Point Phase):**
   * Oyuncu, **7** gelmeden önce belirlenen hedef sayıyı tekrar tutturursa **kazanır**.
   * Hedef sayıdan önce **7** gelirse **kaybeder**.

### Olasılık Hesabı
İki altı yüzlü zarda toplam $6 \times 6 = 36$ farklı kombinasyon vardır:
* **7 gelme kombinasyonu:** 6 farklı yol (`1+6, 2+5, 3+4, 4+3, 5+2, 6+1`)
* **Hedef sayı kombinasyonları:**
  * `4` veya `10` → 3 yol
  * `5` veya `9` → 4 yol
  * `6` veya `8` → 5 yol

Hedef aşamasındaki kazanma olasılığı şu formülle dinamik olarak hesaplanır:
$$\text{Kazanma Olasılığı} = \frac{\text{Hedef Sayının Kombinasyon Sayısı}}{\text{Hedef Sayının Kombinasyon Sayısı} + 6}$$

*(Örneğin; hedef `4` için $\frac{3}{9} \approx \%33.3$, hedef `5` için $\frac{4}{10} = \%40.0$, hedef `6` veya `8` için $\frac{5}{11} \approx \%45.5$)*

---

## Öne Çıkan Özellikler

* **Etkileşimli Swing Arayüzü:** Koyu masa teması, zar görselleştirmesi, hızlı puan belirleme butonları (`+10`, `+50`, `+100`, `Max`), tur ve durum bilgilendirme çubuğu.
* **Canlı Olasılık Takibi:** Hedef sayı belirlendiğinde, o sayının 7'den önce gelme olasılığının anlık olarak hesaplanıp ekranda gösterilmesi.
* **Zar Toplam Dağılım Grafiği (`SumChartPanel`):** Her atışta elde edilen zar toplamlarının (2–12 arası) gerçek frekansını teorik olasılık çizgileriyle karşılaştıran canlı sütun grafiği.
* **Oturum İstatistikleri ve Geçmiş:** Toplam atış sayısı (`Total Rolls`), galibiyet/mağlubiyet sayıları (`Wins`/`Losses`), güncel seri (`Current Streak`), kazanma oranı (`Win Rate`) ve kaydırılabilir atış geçmişi (`Roll History`).

---

## Proje Dosya Yapısı ve Sınıflar

### `Player.java`
Oyuncunun sanal kredi bakiyesini ve o tur için belirlediği puanı yönetir.
* `placeBet(int amount)` — Girilen tutar geçerliyse ve bakiye yeterliyse `true` döner.
* `winBet()` / `loseBet()` — Tur sonucuna göre tutarı bakiyeye ekler veya düşer.
* `getBalance()` / `getCurrentBet()` — Güncel bakiye ve aktif tur puanını döner.

### `GameEngine.java`
Craps kurallarını, zar üretimini, olasılık hesabını ve tur sayaçlarını yönetir.
* `rollDice()` — İki rastgele zar değeri üretir (`int[]`).
* `checkResult(int die1, int die2)` — Atış sonucunu değerlendirip oyun durum mesajını döner.
* `getPointProbability()` — Hedef sayıyı 7 gelmeden tutturma olasılığını (%) hesaplar.
* `resetGame()` — Yeni tur için hedef sayı ve oyun durumunu sıfırlar.
* `getTargetPoint()`, `isGameOver()` — Oyun durumu bilgileri.
* `getTotalRolls()`, `getWinCount()`, `getLoseCount()`, `getCurrentStreak()` — Oturum istatistikleri.

### `SumChartPanel.java`
Zar toplamlarının (2–12) dağılımını teorik beklenti çizgileriyle birlikte çizen özel Swing bileşenidir.

### `CrapsUI.java`
Tüm arka plan sınıflarını (`Player`, `GameEngine`, `SumChartPanel`) birleştiren, kullanıcı etkileşimlerini ve görsel akışı yöneten ana arayüz sınıfıdır.

---

## Kurulum ve Çalıştırma

Projeyi bilgisayarınızda derleyip çalıştırmak için **Java (JDK 8+)** kurulu olmalıdır.

```bash
# 1. Projeyi klonlayın
git clone [https://github.com/merveebal/Craps-Visual-Project.git](https://github.com/merveebal/Craps-Visual-Project.git)
cd Craps-Visual-Project

# 2. Tüm Java sınıflarını derleyin
javac Player.java GameEngine.java SumChartPanel.java CrapsUI.java

# 3. Uygulamayı başlatın
java CrapsUI
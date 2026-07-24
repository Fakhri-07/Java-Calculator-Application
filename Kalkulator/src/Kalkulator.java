import javax.swing.*;
import java.awt.*;
import java.math.BigInteger;
import java.text.DecimalFormat;

/**
 * ============================================================
 * KALKULATOR LENGKAP JAVA
 * ============================================================
 * Aplikasi kalkulator desktop menggunakan Java Swing (JFrame).
 * Dibuat tanpa GUI Builder NetBeans - seluruh komponen dibuat
 * secara manual melalui kode program (pure coding).
 *
 * Layar menampilkan EKSPRESI BERJALAN, misalnya saat menekan
 * 5, lalu +, lalu 3, layar akan menampilkan "5+3" (bukan hanya
 * salah satu angkanya saja), sehingga pengguna dapat melihat
 * seluruh proses perhitungan yang sedang diketik.
 *
 * Fitur yang didukung:
 * - Operasi dasar: tambah, kurang, kali, bagi, modulus, persentase
 * - Operasi lanjutan: pangkat, akar kuadrat, kuadrat, kubik,
 *   nilai mutlak, faktorial, kebalikan (1/x)
 * - Logaritma: log (basis 10), ln (basis e)
 * - Trigonometri: sin, cos, tan (dalam derajat)
 * - Konversi: derajat ke radian, radian ke derajat
 * - Konstanta: PI, Euler (e), dan bilangan acak (random)
 *
 * @author Senior Java Developer
 */
public class Kalkulator extends JFrame {

    // ========================================================
    // KOMPONEN TAMPILAN (GUI)
    // ========================================================
    private JTextField layarHasil; // Layar untuk menampilkan ekspresi/hasil

    // ========================================================
    // VARIABEL STATUS PERHITUNGAN
    // ========================================================
    private String teksEkspresi = "0";        // Seluruh teks yang tampil di layar (misal "5+3")
    private int posisiOperandMulai = 0;        // Indeks awal operand yang SEDANG diketik di teksEkspresi
    private double angkaPertama = 0.0;         // Operand pertama yang sudah "dikunci" saat operator ditekan
    private String operatorAktif = "";         // Kode operator internal yang sedang aktif (+, -, *, /, pow, mod)
    private String simbolOperatorSaatIni = ""; // Simbol operator yang tampil di layar (misal "+", " Mod ", "^")
    private boolean mulaiInputBaru = true;     // Penanda: input angka berikutnya adalah operand baru

    // Formatter untuk merapikan tampilan angka desimal (maks 10 digit di belakang koma)
    private final DecimalFormat formatAngka = new DecimalFormat("#.##########");

    // ========================================================
    // KONSTRUKTOR
    // ========================================================
    public Kalkulator() {
        aturFrame();
        initComponents();
    }

    // ========================================================
    // PENGATURAN FRAME UTAMA
    // ========================================================
    private void aturFrame() {
        setTitle("Kalkulator Lengkap Java");
        setSize(450, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Tampil di tengah layar
        setResizable(false);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(30, 30, 30));
    }

    // ========================================================
    // INISIALISASI SELURUH KOMPONEN GUI
    // ========================================================
    private void initComponents() {
        // Panel layar hasil diletakkan di bagian atas (NORTH)
        add(buatPanelLayar(), BorderLayout.NORTH);

        // Panel tengah berisi panel ilmiah (atas) dan panel standar (bawah)
        JPanel panelTengah = new JPanel();
        panelTengah.setLayout(new GridLayout(2, 1, 0, 8));
        panelTengah.setBackground(new Color(30, 30, 30));
        panelTengah.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        panelTengah.add(buatPanelIlmiah());
        panelTengah.add(buatPanelStandar());

        add(panelTengah, BorderLayout.CENTER);
    }

    // ========================================================
    // PANEL LAYAR (TEXTFIELD HASIL)
    // ========================================================
    private JPanel buatPanelLayar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(30, 30, 30));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 15, 10, 15));

        layarHasil = new JTextField("0");
        layarHasil.setFont(new Font("Segoe UI", Font.BOLD, 36));
        layarHasil.setHorizontalAlignment(JTextField.RIGHT);
        layarHasil.setEditable(false); // Hanya bisa diisi lewat tombol
        layarHasil.setBackground(new Color(20, 20, 20));
        layarHasil.setForeground(Color.WHITE);
        layarHasil.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        layarHasil.setCaretColor(Color.WHITE);

        panel.add(layarHasil, BorderLayout.CENTER);
        return panel;
    }

    // ========================================================
    // PANEL TOMBOL ILMIAH (OPERASI LANJUTAN)
    // ========================================================
    private JPanel buatPanelIlmiah() {
        JPanel panel = new JPanel(new GridLayout(6, 3, 6, 6));
        panel.setBackground(new Color(30, 30, 30));

        String[] tombolIlmiah = {
            "sin", "cos", "tan",
            "log", "ln", "x^y",
            "√", "x²", "x³",
            "|x|", "n!", "1/x",
            "°→rad", "rad→°", "Mod",
            "π", "e", "Rand"
        };

        for (String teks : tombolIlmiah) {
            JButton tombol = buatTombol(teks, new Color(60, 63, 65), Color.WHITE, 13);
            tombol.addActionListener(e -> prosesTombol(teks));
            panel.add(tombol);
        }
        return panel;
    }

    // ========================================================
    // PANEL TOMBOL STANDAR (ANGKA, OPERATOR DASAR, KONTROL)
    // ========================================================
    private JPanel buatPanelStandar() {
        JPanel panel = new JPanel(new GridLayout(7, 3, 6, 6));
        panel.setBackground(new Color(30, 30, 30));

        String[][] susunanTombol = {
            {"C", "CE", "DEL"},
            {"7", "8", "9"},
            {"4", "5", "6"},
            {"1", "2", "3"},
            {"0", ".", "+/-"},
            {"÷", "×", "-"},
            {"+", "%", "="}
        };

        for (String[] baris : susunanTombol) {
            for (String teks : baris) {
                Color warnaLatar;
                Color warnaTeks = Color.WHITE;

                if (teks.equals("C") || teks.equals("CE") || teks.equals("DEL")) {
                    warnaLatar = new Color(178, 34, 34); // Merah untuk tombol hapus
                } else if (teks.equals("÷") || teks.equals("×") || teks.equals("-") || teks.equals("+")) {
                    warnaLatar = new Color(255, 149, 0); // Oranye untuk operator dasar
                } else if (teks.equals("=")) {
                    warnaLatar = new Color(34, 139, 87); // Hijau untuk tombol sama dengan
                } else {
                    warnaLatar = new Color(70, 70, 70); // Abu-abu untuk angka & lainnya
                }

                JButton tombol = buatTombol(teks, warnaLatar, warnaTeks, 18);
                tombol.addActionListener(e -> prosesTombol(teks));
                panel.add(tombol);
            }
        }
        return panel;
    }

    // ========================================================
    // METHOD PEMBANTU: MEMBUAT TOMBOL DENGAN GAYA SERAGAM
    // ========================================================
    private JButton buatTombol(String teks, Color warnaLatar, Color warnaTeks, int ukuranFont) {
        JButton tombol = new JButton(teks);
        tombol.setFont(new Font("Segoe UI", Font.BOLD, ukuranFont));
        tombol.setBackground(warnaLatar);
        tombol.setForeground(warnaTeks);
        tombol.setFocusPainted(false);
        tombol.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        tombol.setOpaque(true);
        tombol.setBorderPainted(false);
        return tombol;
    }

    // ========================================================
    // DISPATCHER UTAMA: MEMPROSES SETIAP KLIK TOMBOL
    // ========================================================
    private void prosesTombol(String perintah) {
        try {
            switch (perintah) {
                // ---- Input angka 0-9 ----
                case "0": case "1": case "2": case "3": case "4":
                case "5": case "6": case "7": case "8": case "9":
                    tambahAngka(perintah);
                    break;

                // ---- Input titik desimal ----
                case ".":
                    tambahTitikDesimal();
                    break;

                // ---- Operator biner (butuh 2 operand), simbol ditampilkan langsung di layar ----
                case "+":
                    aturOperator("+", "+");
                    break;
                case "-":
                    aturOperator("-", "-");
                    break;
                case "×":
                    aturOperator("*", "×");
                    break;
                case "÷":
                    aturOperator("/", "÷");
                    break;
                case "x^y":
                    aturOperator("pow", "^");
                    break;
                case "Mod":
                    aturOperator("mod", " Mod ");
                    break;

                // ---- Tombol sama dengan ----
                case "=":
                    hitungHasil();
                    break;

                // ---- Tombol kontrol ----
                case "C":
                    bersihkanSemua();
                    break;
                case "CE":
                    bersihkanEntri();
                    break;
                case "DEL":
                    hapusKarakterTerakhir();
                    break;
                case "+/-":
                    balikTanda();
                    break;
                case "%":
                    hitungPersentase();
                    break;

                // ---- Fungsi satu operand (operasi lanjutan) ----
                case "√": fungsiSatuOperand("√"); break;
                case "x²": fungsiSatuOperand("x²"); break;
                case "x³": fungsiSatuOperand("x³"); break;
                case "|x|": fungsiSatuOperand("|x|"); break;
                case "n!": fungsiSatuOperand("n!"); break;
                case "1/x": fungsiSatuOperand("1/x"); break;
                case "log": fungsiSatuOperand("log"); break;
                case "ln": fungsiSatuOperand("ln"); break;
                case "sin": fungsiSatuOperand("sin"); break;
                case "cos": fungsiSatuOperand("cos"); break;
                case "tan": fungsiSatuOperand("tan"); break;
                case "°→rad": fungsiSatuOperand("°→rad"); break;
                case "rad→°": fungsiSatuOperand("rad→°"); break;

                // ---- Konstanta & bilangan acak ----
                case "π":
                    mulaiOperandBaruJikaPerlu();
                    gantiOperandSaatIni(formatAngka.format(Math.PI));
                    mulaiInputBaru = true;
                    break;
                case "e":
                    mulaiOperandBaruJikaPerlu();
                    gantiOperandSaatIni(formatAngka.format(Math.E));
                    mulaiInputBaru = true;
                    break;
                case "Rand":
                    mulaiOperandBaruJikaPerlu();
                    gantiOperandSaatIni(formatAngka.format(Math.random()));
                    mulaiInputBaru = true;
                    break;

                default:
                    break;
            }
        } catch (ArithmeticException ex) {
            // Menangani seluruh error matematika (pembagian nol, faktorial negatif, dll)
            tampilkanError(ex.getMessage());
        } catch (NumberFormatException ex) {
            // Menangani input kosong / karakter tidak valid
            tampilkanError("Input tidak valid atau kosong. Masukkan angka yang benar.");
        } catch (Exception ex) {
            // Menangani error tak terduga lainnya
            tampilkanError("Terjadi kesalahan: " + ex.getMessage());
        }
    }

    // ========================================================
    // MEMPERBARUI TAMPILAN LAYAR (TEKS + UKURAN FONT MENYESUAIKAN PANJANG)
    // ========================================================
    private void perbaruiLayar() {
        int panjang = teksEkspresi.length();
        int ukuranFont;
        if (panjang <= 10) {
            ukuranFont = 36;
        } else if (panjang <= 16) {
            ukuranFont = 28;
        } else if (panjang <= 22) {
            ukuranFont = 22;
        } else {
            ukuranFont = 18;
        }
        layarHasil.setFont(new Font("Segoe UI", Font.BOLD, ukuranFont));
        layarHasil.setText(teksEkspresi);
    }

    // ========================================================
    // MEMULAI OPERAND (ANGKA) BARU JIKA DIPERLUKAN
    // ========================================================
    // Dipanggil sebelum mengetik angka/titik/konstanta. Jika mulaiInputBaru
    // bernilai true: apabila belum ada operator aktif (artinya hasil sebelumnya
    // sudah final / baru saja C), teksEkspresi dikosongkan agar angka baru
    // menggantikan tampilan lama. Namun jika ada operator aktif (misal "5+"
    // sudah tampil), teksEkspresi TIDAK dikosongkan supaya prefix "5+" tetap
    // terlihat, dan operand baru akan disambung tepat setelah simbol operator.
    private void mulaiOperandBaruJikaPerlu() {
        if (mulaiInputBaru) {
            if (operatorAktif.isEmpty()) {
                teksEkspresi = "";
            }
            posisiOperandMulai = teksEkspresi.length();
            mulaiInputBaru = false;
        }
    }

    // ========================================================
    // MENGGANTI OPERAND YANG SEDANG DIKETIK DENGAN TEKS HASIL BARU
    // ========================================================
    private void gantiOperandSaatIni(String hasilTeks) {
        teksEkspresi = teksEkspresi.substring(0, posisiOperandMulai) + hasilTeks;
        perbaruiLayar();
    }

    // ========================================================
    // INPUT ANGKA
    // ========================================================
    private void tambahAngka(String digit) {
        mulaiOperandBaruJikaPerlu();
        teksEkspresi += digit;
        perbaruiLayar();
    }

    // ========================================================
    // INPUT TITIK DESIMAL
    // ========================================================
    private void tambahTitikDesimal() {
        mulaiOperandBaruJikaPerlu();
        String operandSaatIni = teksEkspresi.substring(posisiOperandMulai);
        if (operandSaatIni.isEmpty()) {
            teksEkspresi += "0.";
        } else if (!operandSaatIni.contains(".")) {
            teksEkspresi += ".";
        }
        perbaruiLayar();
    }

    // ========================================================
    // MENGATUR OPERATOR BINER (+, -, ×, ÷, x^y, Mod)
    // Simbol operator LANGSUNG ditambahkan ke teksEkspresi sehingga
    // pengguna dapat melihat angka pertama dan simbol operatornya
    // sebelum mengetik angka kedua. Contoh: "5" -> tekan "+" -> layar "5+"
    // ========================================================
    private void aturOperator(String kodeOperator, String simbolTampilan) {
        if (!operatorAktif.isEmpty()) {
            if (!mulaiInputBaru) {
                // Operand kedua sudah diketik -> hitung dulu (mendukung operasi berantai)
                double angkaKedua = ambilNilaiOperandSaatIni();
                double hasilSementara = hitungOperasi(operatorAktif, angkaPertama, angkaKedua);
                periksaHasilValid(hasilSementara);
                angkaPertama = hasilSementara;
                teksEkspresi = formatAngka.format(hasilSementara);
            } else {
                // Operator ditekan dua kali berturut-turut -> ganti operator sebelumnya saja
                teksEkspresi = teksEkspresi.substring(0, teksEkspresi.length() - simbolOperatorSaatIni.length());
            }
        } else {
            angkaPertama = ambilNilaiOperandSaatIni();
        }

        operatorAktif = kodeOperator;
        simbolOperatorSaatIni = simbolTampilan;
        teksEkspresi += simbolTampilan;
        posisiOperandMulai = teksEkspresi.length();
        mulaiInputBaru = true;
        perbaruiLayar();
    }

    // ========================================================
    // MENGAMBIL NILAI NUMERIK DARI OPERAND YANG SEDANG DIKETIK (DENGAN VALIDASI)
    // ========================================================
    private double ambilNilaiOperandSaatIni() {
        String operand = teksEkspresi.substring(posisiOperandMulai).trim();
        if (operand.isEmpty()) {
            throw new NumberFormatException("Input kosong");
        }
        // Tangani angka negatif yang ditampilkan dalam kurung, misal "(-5)"
        if (operand.startsWith("(") && operand.endsWith(")")) {
            operand = operand.substring(1, operand.length() - 1);
        }
        return Double.parseDouble(operand); // Melempar NumberFormatException jika karakter tidak valid
    }

    // ========================================================
    // MENGHITUNG SATU OPERASI BINER (DIPAKAI OLEH '=' DAN OPERASI BERANTAI)
    // ========================================================
    private double hitungOperasi(String kodeOperator, double a, double b) {
        switch (kodeOperator) {
            case "+":
                return a + b;
            case "-":
                return a - b;
            case "*":
                return a * b;
            case "/":
                if (b == 0) {
                    throw new ArithmeticException("Tidak dapat membagi dengan nol");
                }
                return a / b;
            case "mod":
                if (b == 0) {
                    throw new ArithmeticException("Tidak dapat melakukan modulus dengan nol");
                }
                return a % b;
            case "pow":
                return Math.pow(a, b);
            default:
                return b;
        }
    }

    // ========================================================
    // MENGHITUNG HASIL AKHIR (SAAT TOMBOL '=' DITEKAN)
    // ========================================================
    private void hitungHasil() {
        if (operatorAktif.isEmpty()) {
            return; // Tidak ada operasi yang perlu dihitung
        }

        double angkaKedua = ambilNilaiOperandSaatIni();
        double hasil = hitungOperasi(operatorAktif, angkaPertama, angkaKedua);

        periksaHasilValid(hasil);
        teksEkspresi = formatAngka.format(hasil);
        operatorAktif = "";
        simbolOperatorSaatIni = "";
        posisiOperandMulai = 0;
        mulaiInputBaru = true;
        perbaruiLayar();
    }

    // ========================================================
    // FUNGSI SATU OPERAND (OPERASI LANJUTAN, LOG, TRIGONOMETRI, DLL)
    // Hasil menggantikan operand yang sedang diketik saja, sehingga
    // prefix ekspresi sebelumnya (misal "5+") tetap terlihat.
    // ========================================================
    private void fungsiSatuOperand(String jenisFungsi) {
        double nilai = ambilNilaiOperandSaatIni();
        String hasilTeks;

        switch (jenisFungsi) {
            case "√":
                if (nilai < 0) {
                    throw new ArithmeticException("Akar kuadrat dari bilangan negatif tidak terdefinisi");
                }
                hasilTeks = formatAngka.format(Math.sqrt(nilai));
                break;
            case "x²":
                hasilTeks = formatAngka.format(Math.pow(nilai, 2));
                break;
            case "x³":
                hasilTeks = formatAngka.format(Math.pow(nilai, 3));
                break;
            case "|x|":
                hasilTeks = formatAngka.format(Math.abs(nilai));
                break;
            case "n!":
                hasilTeks = hitungFaktorial(nilai);
                break;
            case "1/x":
                if (nilai == 0) {
                    throw new ArithmeticException("Tidak dapat membagi dengan nol");
                }
                hasilTeks = formatAngka.format(1 / nilai);
                break;
            case "log":
                if (nilai <= 0) {
                    throw new ArithmeticException("Logaritma hanya berlaku untuk bilangan positif");
                }
                hasilTeks = formatAngka.format(Math.log10(nilai));
                break;
            case "ln":
                if (nilai <= 0) {
                    throw new ArithmeticException("Logaritma natural hanya berlaku untuk bilangan positif");
                }
                hasilTeks = formatAngka.format(Math.log(nilai));
                break;
            case "sin":
                // Input dianggap dalam satuan derajat
                hasilTeks = formatAngka.format(Math.sin(Math.toRadians(nilai)));
                break;
            case "cos":
                hasilTeks = formatAngka.format(Math.cos(Math.toRadians(nilai)));
                break;
            case "tan":
                hasilTeks = formatAngka.format(Math.tan(Math.toRadians(nilai)));
                break;
            case "°→rad":
                hasilTeks = formatAngka.format(Math.toRadians(nilai));
                break;
            case "rad→°":
                hasilTeks = formatAngka.format(Math.toDegrees(nilai));
                break;
            default:
                hasilTeks = teksEkspresi.substring(posisiOperandMulai);
        }

        gantiOperandSaatIni(hasilTeks);
        mulaiInputBaru = true;
    }

    // ========================================================
    // FAKTORIAL (MENGGUNAKAN BigInteger AGAR TIDAK OVERFLOW)
    // ========================================================
    private String hitungFaktorial(double nilai) {
        if (nilai < 0) {
            throw new ArithmeticException("Faktorial bilangan negatif tidak didukung");
        }
        if (nilai != Math.floor(nilai)) {
            throw new ArithmeticException("Faktorial hanya berlaku untuk bilangan bulat (bukan desimal)");
        }
        if (nilai > 170) {
            throw new ArithmeticException("Angka terlalu besar untuk dihitung faktorialnya");
        }

        long n = (long) nilai;
        BigInteger hasil = BigInteger.ONE;
        for (long i = 2; i <= n; i++) {
            hasil = hasil.multiply(BigInteger.valueOf(i));
        }
        return hasil.toString();
    }

    // ========================================================
    // PERSENTASE
    // ========================================================
    private void hitungPersentase() {
        double nilai = ambilNilaiOperandSaatIni();
        double hasil;

        if (!operatorAktif.isEmpty()) {
            // Contoh: 200 + 10% -> dianggap 10% dari angkaPertama (200)
            hasil = angkaPertama * (nilai / 100.0);
        } else {
            // Persentase langsung: 50% -> 0.5
            hasil = nilai / 100.0;
        }

        periksaHasilValid(hasil);
        gantiOperandSaatIni(formatAngka.format(hasil));
        mulaiInputBaru = true;
    }

    // ========================================================
    // MEMBALIK TANDA (POSITIF <-> NEGATIF)
    // ========================================================
    private void balikTanda() {
        double nilai = ambilNilaiOperandSaatIni();
        double hasilNilai = nilai * -1;
        String hasilFormat = formatAngka.format(hasilNilai);
        // Jika angka negatif ini menyambung setelah operator (bukan operand pertama),
        // bungkus dengan kurung agar ekspresi tetap terbaca jelas, misal "5+(-3)"
        String tampilan = (posisiOperandMulai > 0 && hasilNilai < 0) ? "(" + hasilFormat + ")" : hasilFormat;
        gantiOperandSaatIni(tampilan);
    }

    // ========================================================
    // TOMBOL C: MEMBERSIHKAN SEMUA STATUS KALKULATOR
    // ========================================================
    private void bersihkanSemua() {
        teksEkspresi = "0";
        posisiOperandMulai = 0;
        angkaPertama = 0.0;
        operatorAktif = "";
        simbolOperatorSaatIni = "";
        mulaiInputBaru = true;
        perbaruiLayar();
    }

    // ========================================================
    // TOMBOL CE: MEMBERSIHKAN ENTRI SAAT INI SAJA (PREFIX OPERATOR TETAP ADA)
    // ========================================================
    private void bersihkanEntri() {
        teksEkspresi = teksEkspresi.substring(0, posisiOperandMulai);
        if (teksEkspresi.isEmpty()) {
            teksEkspresi = "0";
        }
        mulaiInputBaru = true;
        perbaruiLayar();
    }

    // ========================================================
    // TOMBOL DEL: MENGHAPUS SATU KARAKTER TERAKHIR
    // ========================================================
    private void hapusKarakterTerakhir() {
        if (teksEkspresi.length() > posisiOperandMulai) {
            // Masih ada karakter operand yang bisa dihapus satu per satu
            teksEkspresi = teksEkspresi.substring(0, teksEkspresi.length() - 1);
            if (teksEkspresi.isEmpty()) {
                teksEkspresi = "0";
            }
        } else if (!operatorAktif.isEmpty()) {
            // Operand belum diketik -> hapus simbol operator, kembali ke angka pertama
            teksEkspresi = teksEkspresi.substring(0, posisiOperandMulai - simbolOperatorSaatIni.length());
            operatorAktif = "";
            simbolOperatorSaatIni = "";
            posisiOperandMulai = 0;
            mulaiInputBaru = false;
            if (teksEkspresi.isEmpty()) {
                teksEkspresi = "0";
            }
        } else {
            teksEkspresi = "0";
        }
        perbaruiLayar();
    }

    // ========================================================
    // VALIDASI HASIL PERHITUNGAN (NaN / Infinity)
    // ========================================================
    private void periksaHasilValid(double hasil) {
        if (Double.isNaN(hasil) || Double.isInfinite(hasil)) {
            throw new ArithmeticException("Hasil perhitungan tidak valid atau di luar jangkauan angka");
        }
    }

    // ========================================================
    // MENAMPILKAN PESAN ERROR MENGGUNAKAN JOptionPane
    // ========================================================
    private void tampilkanError(String pesan) {
        JOptionPane.showMessageDialog(
                this,
                pesan,
                "Kesalahan Perhitungan",
                JOptionPane.ERROR_MESSAGE
        );
        bersihkanSemua(); // Reset kalkulator setelah error agar siap dipakai lagi
    }

    // ========================================================
    // METHOD MAIN: TITIK MASUK APLIKASI
    // ========================================================
    public static void main(String[] args) {
        // Menjalankan GUI di Event Dispatch Thread (praktik terbaik Swing)
        SwingUtilities.invokeLater(() -> {
            new Kalkulator().setVisible(true);
        });
    }
}

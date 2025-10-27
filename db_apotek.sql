-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Oct 27, 2025 at 11:08 AM
-- Server version: 10.4.32-MariaDB-log
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `db_apotek`
--

DELIMITER $$
--
-- Procedures
--
CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_buat_transaksi` (IN `p_user_id` INT, IN `p_nomor_transaksi` VARCHAR(50), IN `p_total_item` INT, IN `p_subtotal` DECIMAL(10,2), IN `p_diskon` DECIMAL(10,2), IN `p_pajak` DECIMAL(10,2), IN `p_total_bayar` DECIMAL(10,2), IN `p_uang_bayar` DECIMAL(10,2), IN `p_kembalian` DECIMAL(10,2), IN `p_nama_customer` VARCHAR(100))   BEGIN
    INSERT INTO transaksi (nomor_transaksi, user_id, total_item, subtotal, diskon, pajak, total_bayar, uang_bayar, kembalian, nama_customer)
    VALUES (p_nomor_transaksi, p_user_id, p_total_item, p_subtotal, p_diskon, p_pajak, p_total_bayar, p_uang_bayar, p_kembalian, p_nama_customer);
    
    SELECT LAST_INSERT_ID() AS transaksi_id;
END$$

CREATE DEFINER=`root`@`localhost` PROCEDURE `sp_kurangi_stok` (IN `p_obat_id` INT, IN `p_jumlah` INT)   BEGIN
    UPDATE obat SET stok = stok - p_jumlah WHERE obat_id = p_obat_id;
END$$

DELIMITER ;

-- --------------------------------------------------------

--
-- Table structure for table `bentuk_obat`
--

CREATE TABLE `bentuk_obat` (
  `bentuk_id` int(11) NOT NULL,
  `merk_id` int(11) NOT NULL,
  `nama_bentuk` enum('tablet','kapsul','cair','salep','sirup') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `bentuk_obat`
--

INSERT INTO `bentuk_obat` (`bentuk_id`, `merk_id`, `nama_bentuk`) VALUES
(1, 1, 'tablet'),
(2, 1, 'kapsul'),
(3, 1, 'cair'),
(4, 2, 'tablet'),
(5, 2, 'kapsul'),
(6, 3, 'tablet'),
(7, 3, 'cair'),
(8, 4, 'tablet'),
(9, 4, 'kapsul'),
(12, 6, 'kapsul'),
(13, 6, 'tablet');

-- --------------------------------------------------------

--
-- Table structure for table `detail_transaksi`
--

CREATE TABLE `detail_transaksi` (
  `detail_id` int(11) NOT NULL,
  `transaksi_id` int(11) NOT NULL,
  `obat_id` int(11) NOT NULL,
  `nama_obat` varchar(255) NOT NULL,
  `harga_satuan` decimal(10,2) NOT NULL,
  `jumlah` int(11) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `detail_transaksi`
--

INSERT INTO `detail_transaksi` (`detail_id`, `transaksi_id`, `obat_id`, `nama_obat`, `harga_satuan`, `jumlah`, `subtotal`) VALUES
(1, 1, 9, 'Dukolax tablet Ducolax 1 Strip', 10000.00, 1, 10000.00);

-- --------------------------------------------------------

--
-- Table structure for table `jenis_obat`
--

CREATE TABLE `jenis_obat` (
  `jenis_id` int(11) NOT NULL,
  `kategori_id` int(11) NOT NULL,
  `nama_jenis` enum('generik','paten') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `jenis_obat`
--

INSERT INTO `jenis_obat` (`jenis_id`, `kategori_id`, `nama_jenis`) VALUES
(1, 1, 'generik'),
(2, 1, 'paten'),
(4, 3, 'paten'),
(5, 6, 'paten'),
(7, 3, 'generik'),
(8, 6, 'generik');

-- --------------------------------------------------------

--
-- Table structure for table `kategori_penyakit`
--

CREATE TABLE `kategori_penyakit` (
  `kategori_id` int(11) NOT NULL,
  `nama_kategori` varchar(100) NOT NULL,
  `deskripsi` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `kategori_penyakit`
--

INSERT INTO `kategori_penyakit` (`kategori_id`, `nama_kategori`, `deskripsi`) VALUES
(1, 'Demam/Panas', 'Obat untuk menurunkan demam dan panas'),
(2, 'Sakit Kepala', 'Obat untuk mengatasi sakit kepala'),
(3, 'Batuk', 'Obat untuk meredakan batuk'),
(4, 'Flu', 'Obat untuk mengatasi gejala flu'),
(5, 'Maag', 'Obat untuk mengatasi asam lambung'),
(6, 'Mencret', 'Obat Mencret');

-- --------------------------------------------------------

--
-- Table structure for table `log_aktivitas`
--

CREATE TABLE `log_aktivitas` (
  `log_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `aktivitas` varchar(255) NOT NULL,
  `detail` text DEFAULT NULL,
  `waktu` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `log_aktivitas`
--

INSERT INTO `log_aktivitas` (`log_id`, `user_id`, `aktivitas`, `detail`, `waktu`) VALUES
(1, 1, 'INSERT OBAT', 'Menambah obat: DCX-TAB-500', '2025-10-14 09:41:01');

-- --------------------------------------------------------

--
-- Table structure for table `merk_obat`
--

CREATE TABLE `merk_obat` (
  `merk_id` int(11) NOT NULL,
  `jenis_id` int(11) NOT NULL,
  `nama_merk` varchar(100) NOT NULL,
  `pabrik` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `merk_obat`
--

INSERT INTO `merk_obat` (`merk_id`, `jenis_id`, `nama_merk`, `pabrik`) VALUES
(1, 1, 'Paracetamol', 'Kimia Farma'),
(2, 1, 'Ibuprofen', 'Indofarma'),
(3, 2, 'Panadol', 'GSK'),
(4, 2, 'Bodrexin', 'Tempo Scan Pacific'),
(6, 5, 'Dukolax', 'Indofood');

-- --------------------------------------------------------

--
-- Table structure for table `obat`
--

CREATE TABLE `obat` (
  `obat_id` int(11) NOT NULL,
  `bentuk_id` int(11) NOT NULL,
  `ukuran` varchar(50) NOT NULL,
  `kode_obat` varchar(50) NOT NULL,
  `harga_beli` decimal(10,2) NOT NULL,
  `harga_jual` decimal(10,2) NOT NULL,
  `stok` int(11) NOT NULL DEFAULT 0,
  `stok_minimum` int(11) DEFAULT 10,
  `tanggal_kadaluarsa` date DEFAULT NULL,
  `deskripsi` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `obat`
--

INSERT INTO `obat` (`obat_id`, `bentuk_id`, `ukuran`, `kode_obat`, `harga_beli`, `harga_jual`, `stok`, `stok_minimum`, `tanggal_kadaluarsa`, `deskripsi`, `created_at`, `updated_at`) VALUES
(1, 3, '10ml', 'PCT-CAR-010', 5000.00, 8000.00, 50, 10, '2026-12-31', NULL, '2025-10-09 09:46:22', '2025-10-09 09:46:22'),
(2, 3, '20ml', 'PCT-CAR-020', 9000.00, 14000.00, 40, 10, '2026-12-31', NULL, '2025-10-09 09:46:22', '2025-10-09 09:46:22'),
(3, 3, '30ml', 'PCT-CAR-030', 13000.00, 20000.00, 30, 10, '2026-12-31', NULL, '2025-10-09 09:46:22', '2025-10-09 09:46:22'),
(4, 1, '500mg (Strip 10)', 'PCT-TAB-500', 2000.00, 3500.00, 100, 10, '2026-12-31', NULL, '2025-10-09 09:46:22', '2025-10-09 09:46:22'),
(5, 1, '500mg (Box 100)', 'PCT-TAB-500B', 18000.00, 30000.00, 20, 10, '2026-12-31', NULL, '2025-10-09 09:46:22', '2025-10-09 09:46:22'),
(6, 2, '500mg (Strip 10)', 'PCT-KPS-500', 3000.00, 5000.00, 80, 10, '2026-12-31', NULL, '2025-10-09 09:46:22', '2025-10-09 09:46:22'),
(7, 6, '500mg (Strip 4)', 'PND-TAB-500', 8000.00, 12000.00, 60, 10, '2026-12-31', NULL, '2025-10-09 09:46:22', '2025-10-09 09:46:22'),
(8, 8, '500mg (Strip 4)', 'BDX-TAB-500', 7000.00, 11000.00, 70, 10, '2026-12-31', NULL, '2025-10-09 09:46:22', '2025-10-09 09:46:22'),
(9, 13, 'Ducolax 1 Strip', 'DCX-TAB-500', 50000.00, 10000.00, 99, 10, '2025-10-15', '', '2025-10-14 09:41:01', '2025-10-14 09:41:43');

--
-- Triggers `obat`
--
DELIMITER $$
CREATE TRIGGER `tr_log_insert_obat` AFTER INSERT ON `obat` FOR EACH ROW BEGIN
    INSERT INTO log_aktivitas (user_id, aktivitas, detail)
    VALUES (1, 'INSERT OBAT', CONCAT('Menambah obat: ', NEW.kode_obat));
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Table structure for table `transaksi`
--

CREATE TABLE `transaksi` (
  `transaksi_id` int(11) NOT NULL,
  `nomor_transaksi` varchar(50) NOT NULL,
  `user_id` int(11) NOT NULL,
  `tanggal_transaksi` datetime DEFAULT current_timestamp(),
  `total_item` int(11) NOT NULL,
  `subtotal` decimal(10,2) NOT NULL,
  `diskon` decimal(10,2) DEFAULT 0.00,
  `pajak` decimal(10,2) DEFAULT 0.00,
  `total_bayar` decimal(10,2) NOT NULL,
  `uang_bayar` decimal(10,2) NOT NULL,
  `kembalian` decimal(10,2) NOT NULL,
  `nama_customer` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `transaksi`
--

INSERT INTO `transaksi` (`transaksi_id`, `nomor_transaksi`, `user_id`, `tanggal_transaksi`, `total_item`, `subtotal`, `diskon`, `pajak`, `total_bayar`, `uang_bayar`, `kembalian`, `nama_customer`) VALUES
(1, 'TRX20251014164118', 2, '2025-10-14 16:41:43', 1, 10000.00, 0.00, 0.00, 10000.00, 20000.00, 10000.00, 'test');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password` varchar(255) NOT NULL,
  `nama_lengkap` varchar(100) NOT NULL,
  `role` enum('admin','kasir') NOT NULL,
  `status` enum('aktif','nonaktif') DEFAULT 'aktif',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `username`, `password`, `nama_lengkap`, `role`, `status`, `created_at`) VALUES
(1, 'admin', '0192023a7bbd73250516f069df18b500', 'Administrator', 'admin', 'aktif', '2025-10-09 09:46:21'),
(2, 'kasir1', 'de28f8f7998f23ab4194b51a6029416f', 'Kasir Satu', 'kasir', 'aktif', '2025-10-09 09:46:21');

-- --------------------------------------------------------

--
-- Stand-in structure for view `view_laporan_transaksi`
-- (See below for the actual view)
--
CREATE TABLE `view_laporan_transaksi` (
`transaksi_id` int(11)
,`nomor_transaksi` varchar(50)
,`tanggal_transaksi` datetime
,`kasir` varchar(100)
,`total_item` int(11)
,`subtotal` decimal(10,2)
,`diskon` decimal(10,2)
,`pajak` decimal(10,2)
,`total_bayar` decimal(10,2)
,`nama_customer` varchar(100)
);

-- --------------------------------------------------------

--
-- Stand-in structure for view `view_obat_lengkap`
-- (See below for the actual view)
--
CREATE TABLE `view_obat_lengkap` (
`obat_id` int(11)
,`kode_obat` varchar(50)
,`kategori_penyakit` varchar(100)
,`jenis_obat` enum('generik','paten')
,`nama_merk` varchar(100)
,`pabrik` varchar(100)
,`nama_bentuk` enum('tablet','kapsul','cair','salep','sirup')
,`ukuran` varchar(50)
,`harga_beli` decimal(10,2)
,`harga_jual` decimal(10,2)
,`stok` int(11)
,`stok_minimum` int(11)
,`tanggal_kadaluarsa` date
,`nama_lengkap` varchar(158)
,`status_stok` varchar(12)
);

-- --------------------------------------------------------

--
-- Structure for view `view_laporan_transaksi`
--
DROP TABLE IF EXISTS `view_laporan_transaksi`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_laporan_transaksi`  AS SELECT `t`.`transaksi_id` AS `transaksi_id`, `t`.`nomor_transaksi` AS `nomor_transaksi`, `t`.`tanggal_transaksi` AS `tanggal_transaksi`, `u`.`nama_lengkap` AS `kasir`, `t`.`total_item` AS `total_item`, `t`.`subtotal` AS `subtotal`, `t`.`diskon` AS `diskon`, `t`.`pajak` AS `pajak`, `t`.`total_bayar` AS `total_bayar`, `t`.`nama_customer` AS `nama_customer` FROM (`transaksi` `t` join `users` `u` on(`t`.`user_id` = `u`.`user_id`)) ;

-- --------------------------------------------------------

--
-- Structure for view `view_obat_lengkap`
--
DROP TABLE IF EXISTS `view_obat_lengkap`;

CREATE ALGORITHM=UNDEFINED DEFINER=`root`@`localhost` SQL SECURITY DEFINER VIEW `view_obat_lengkap`  AS SELECT `o`.`obat_id` AS `obat_id`, `o`.`kode_obat` AS `kode_obat`, `kp`.`nama_kategori` AS `kategori_penyakit`, `jo`.`nama_jenis` AS `jenis_obat`, `mo`.`nama_merk` AS `nama_merk`, `mo`.`pabrik` AS `pabrik`, `bo`.`nama_bentuk` AS `nama_bentuk`, `o`.`ukuran` AS `ukuran`, `o`.`harga_beli` AS `harga_beli`, `o`.`harga_jual` AS `harga_jual`, `o`.`stok` AS `stok`, `o`.`stok_minimum` AS `stok_minimum`, `o`.`tanggal_kadaluarsa` AS `tanggal_kadaluarsa`, concat(`mo`.`nama_merk`,' ',`bo`.`nama_bentuk`,' ',`o`.`ukuran`) AS `nama_lengkap`, CASE WHEN `o`.`stok` <= `o`.`stok_minimum` THEN 'Stok Menipis' ELSE 'Stok Cukup' END AS `status_stok` FROM ((((`obat` `o` join `bentuk_obat` `bo` on(`o`.`bentuk_id` = `bo`.`bentuk_id`)) join `merk_obat` `mo` on(`bo`.`merk_id` = `mo`.`merk_id`)) join `jenis_obat` `jo` on(`mo`.`jenis_id` = `jo`.`jenis_id`)) join `kategori_penyakit` `kp` on(`jo`.`kategori_id` = `kp`.`kategori_id`)) ;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `bentuk_obat`
--
ALTER TABLE `bentuk_obat`
  ADD PRIMARY KEY (`bentuk_id`),
  ADD KEY `merk_id` (`merk_id`);

--
-- Indexes for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  ADD PRIMARY KEY (`detail_id`),
  ADD KEY `transaksi_id` (`transaksi_id`),
  ADD KEY `obat_id` (`obat_id`);

--
-- Indexes for table `jenis_obat`
--
ALTER TABLE `jenis_obat`
  ADD PRIMARY KEY (`jenis_id`),
  ADD KEY `kategori_id` (`kategori_id`);

--
-- Indexes for table `kategori_penyakit`
--
ALTER TABLE `kategori_penyakit`
  ADD PRIMARY KEY (`kategori_id`);

--
-- Indexes for table `log_aktivitas`
--
ALTER TABLE `log_aktivitas`
  ADD PRIMARY KEY (`log_id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `merk_obat`
--
ALTER TABLE `merk_obat`
  ADD PRIMARY KEY (`merk_id`),
  ADD KEY `jenis_id` (`jenis_id`);

--
-- Indexes for table `obat`
--
ALTER TABLE `obat`
  ADD PRIMARY KEY (`obat_id`),
  ADD UNIQUE KEY `kode_obat` (`kode_obat`),
  ADD KEY `bentuk_id` (`bentuk_id`),
  ADD KEY `idx_obat_kode` (`kode_obat`),
  ADD KEY `idx_obat_stok` (`stok`);

--
-- Indexes for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD PRIMARY KEY (`transaksi_id`),
  ADD UNIQUE KEY `nomor_transaksi` (`nomor_transaksi`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `idx_transaksi_nomor` (`nomor_transaksi`),
  ADD KEY `idx_transaksi_tanggal` (`tanggal_transaksi`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `bentuk_obat`
--
ALTER TABLE `bentuk_obat`
  MODIFY `bentuk_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  MODIFY `detail_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `jenis_obat`
--
ALTER TABLE `jenis_obat`
  MODIFY `jenis_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `kategori_penyakit`
--
ALTER TABLE `kategori_penyakit`
  MODIFY `kategori_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `log_aktivitas`
--
ALTER TABLE `log_aktivitas`
  MODIFY `log_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `merk_obat`
--
ALTER TABLE `merk_obat`
  MODIFY `merk_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT for table `obat`
--
ALTER TABLE `obat`
  MODIFY `obat_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT for table `transaksi`
--
ALTER TABLE `transaksi`
  MODIFY `transaksi_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `bentuk_obat`
--
ALTER TABLE `bentuk_obat`
  ADD CONSTRAINT `bentuk_obat_ibfk_1` FOREIGN KEY (`merk_id`) REFERENCES `merk_obat` (`merk_id`) ON DELETE CASCADE;

--
-- Constraints for table `detail_transaksi`
--
ALTER TABLE `detail_transaksi`
  ADD CONSTRAINT `detail_transaksi_ibfk_1` FOREIGN KEY (`transaksi_id`) REFERENCES `transaksi` (`transaksi_id`) ON DELETE CASCADE,
  ADD CONSTRAINT `detail_transaksi_ibfk_2` FOREIGN KEY (`obat_id`) REFERENCES `obat` (`obat_id`);

--
-- Constraints for table `jenis_obat`
--
ALTER TABLE `jenis_obat`
  ADD CONSTRAINT `jenis_obat_ibfk_1` FOREIGN KEY (`kategori_id`) REFERENCES `kategori_penyakit` (`kategori_id`) ON DELETE CASCADE;

--
-- Constraints for table `log_aktivitas`
--
ALTER TABLE `log_aktivitas`
  ADD CONSTRAINT `log_aktivitas_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`);

--
-- Constraints for table `merk_obat`
--
ALTER TABLE `merk_obat`
  ADD CONSTRAINT `merk_obat_ibfk_1` FOREIGN KEY (`jenis_id`) REFERENCES `jenis_obat` (`jenis_id`) ON DELETE CASCADE;

--
-- Constraints for table `obat`
--
ALTER TABLE `obat`
  ADD CONSTRAINT `obat_ibfk_1` FOREIGN KEY (`bentuk_id`) REFERENCES `bentuk_obat` (`bentuk_id`) ON DELETE CASCADE;

--
-- Constraints for table `transaksi`
--
ALTER TABLE `transaksi`
  ADD CONSTRAINT `transaksi_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

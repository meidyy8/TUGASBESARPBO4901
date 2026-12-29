-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Waktu pembuatan: 29 Des 2026 pada 12.06
-- Versi server: 10.4.32-MariaDB
-- Versi PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `preloved_swing`
--

-- --------------------------------------------------------

--
-- Struktur dari tabel `cart_items`
--

CREATE TABLE `cart_items` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `product_id` int(11) NOT NULL,
  `qty` int(11) NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Struktur dari tabel `messages`
--

CREATE TABLE `messages` (
  `id` int(11) NOT NULL,
  `sender_id` int(11) NOT NULL,
  `receiver_id` int(11) NOT NULL,
  `content` text NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `messages`
--

INSERT INTO `messages` (`id`, `sender_id`, `receiver_id`, `content`, `created_at`) VALUES
(1, 2, 1, 'bg', '2026-12-29 08:05:39'),
(2, 1, 2, 'knp?', '2026-12-29 08:16:26'),
(3, 2, 1, 'ko gini ya brg ny?', '2026-12-29 09:21:39'),
(4, 3, 1, 'minpre', '2026-12-29 10:56:39'),
(5, 1, 3, 'dengan min pre disini, ada yang bisa di bantu?', '2026-12-29 10:59:41');

-- --------------------------------------------------------

--
-- Struktur dari tabel `orders`
--

CREATE TABLE `orders` (
  `id` int(11) NOT NULL,
  `buyer_id` int(11) NOT NULL,
  `total_amount` double NOT NULL,
  `status` enum('PENDING_PAYMENT','PAID','FAILED') NOT NULL DEFAULT 'PENDING_PAYMENT',
  `shipping_address` text NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `orders`
--

INSERT INTO `orders` (`id`, `buyer_id`, `total_amount`, `status`, `shipping_address`, `created_at`) VALUES
(1, 2, 900000, 'PENDING_PAYMENT', 'Jl. Telekomunikasi No. 1, Bandung', '2026-12-29 06:48:00'),
(2, 2, 900000, 'PAID', 'Jl. Telekomunikasi No. 1, Bandung', '2026-12-29 06:48:06'),
(3, 2, 900000, 'PAID', 'Jl. Telekomunikasi No. 1, Bandung', '2026-12-29 06:48:47'),
(4, 2, 1600000, 'PAID', 'Jl. Telekomunikasi No. 1, Bandung', '2026-12-29 06:54:48'),
(5, 2, 2300000, 'PAID', 'Jl. Telekomunikasi No. 1, Bandung', '2026-12-29 08:03:02'),
(6, 2, 2300000, 'PENDING_PAYMENT', 'Jl. Telekomunikasi No. 1, Bandung', '2026-12-29 08:07:19'),
(7, 2, 2300000, 'PENDING_PAYMENT', 'Jl. Telekomunikasi No. 1, Bandung', '2026-12-29 08:12:21'),
(8, 2, 700000, 'PAID', 'Jl. Telekomunikasi No. 1, Bandung', '2026-12-29 09:22:26'),
(9, 3, 851000, 'PAID', 'Jl. Harapan Jaya, Pontianak', '2026-12-29 10:57:20');

-- --------------------------------------------------------

--
-- Struktur dari tabel `order_items`
--

CREATE TABLE `order_items` (
  `order_id` int(11) NOT NULL,
  `product_id` int(11) NOT NULL,
  `qty` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data untuk tabel `order_items`
--

INSERT INTO `order_items` (`order_id`, `product_id`, `qty`) VALUES
(8, 3, 1),
(9, 7, 1),
(9, 2, 1);

-- --------------------------------------------------------

--
-- Struktur dari tabel `payments`
--

CREATE TABLE `payments` (
  `id` int(11) NOT NULL,
  `order_id` int(11) NOT NULL,
  `provider` varchar(50) NOT NULL DEFAULT 'MIDTRANS_SIM',
  `reference_code` varchar(100) NOT NULL,
  `status` enum('PENDING','SUCCESS','FAILED') NOT NULL DEFAULT 'PENDING',
  `paid_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `payments`
--

INSERT INTO `payments` (`id`, `order_id`, `provider`, `reference_code`, `status`, `paid_at`) VALUES
(1, 1, 'MIDTRANS_SIM', 'MID-SIM-1-9C9AD1', 'PENDING', NULL),
(2, 2, 'MIDTRANS_SIM', 'MID-SIM-2-5634E4', 'SUCCESS', '2026-12-29 06:50:48'),
(3, 3, 'MIDTRANS_SIM', 'MID-SIM-3-570C63', 'SUCCESS', '2026-12-29 06:50:16'),
(4, 4, 'MIDTRANS_SIM', 'MID-SIM-4-5AA1E5', 'SUCCESS', '2026-12-29 06:55:18'),
(5, 5, 'MIDTRANS_SIM', 'MID-SIM-5-69FE59', 'SUCCESS', '2026-12-29 08:04:44'),
(6, 6, 'MIDTRANS_SIM', 'MID-SIM-6-175CB5', 'PENDING', NULL),
(7, 7, 'MIDTRANS_SIM', 'MID-SIM-7-7AF6C6', 'PENDING', NULL),
(8, 8, 'MIDTRANS_SIM', 'MID-SIM-8-116E1F', 'SUCCESS', '2026-12-29 09:22:38'),
(9, 9, 'MIDTRANS_SIM', 'MID-SIM-9-1D4EC0', 'SUCCESS', '2026-12-29 10:57:55');

-- --------------------------------------------------------

--
-- Struktur dari tabel `products`
--

CREATE TABLE `products` (
  `id` int(11) NOT NULL,
  `title` varchar(150) NOT NULL,
  `condition_grade` enum('LIKE_NEW','GOOD','FAIR') NOT NULL DEFAULT 'GOOD',
  `price` double NOT NULL,
  `stock` int(11) NOT NULL DEFAULT 1,
  `description` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `products`
--

INSERT INTO `products` (`id`, `title`, `condition_grade`, `price`, `stock`, `description`) VALUES
(1, 'Mechanical Keyboard 65% Bekas', 'LIKE_NEW', 450000, 0, 'Switch tactile, USB-C normal.'),
(2, 'Kamera Pocket Digital', 'GOOD', 850000, 0, 'Lensa bersih, bonus pouch.'),
(3, 'polaroid', 'GOOD', 700000, 1, 'Bekas'),
(7, 'test', 'FAIR', 1000, 1, 'Bekas');

-- --------------------------------------------------------

--
-- Struktur dari tabel `reports`
--

CREATE TABLE `reports` (
  `id` int(11) NOT NULL,
  `reporter_id` int(11) NOT NULL,
  `order_id` int(11) DEFAULT NULL,
  `subject` varchar(150) NOT NULL,
  `description` text NOT NULL,
  `status` varchar(20) DEFAULT 'OPEN',
  `admin_note` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `reports`
--

INSERT INTO `reports` (`id`, `reporter_id`, `order_id`, `subject`, `description`, `status`, `admin_note`) VALUES
(1, 2, NULL, 'kualitas', 'Laporan Swing', 'SELESAI', 'knp kualitasnya bg?'),
(2, 3, 9, 'min, ente yakin ini layak pakai?', 'Komplain pesanan', 'SELESAI', 'ofkros');

-- --------------------------------------------------------

--
-- Struktur dari tabel `shipments`
--

CREATE TABLE `shipments` (
  `id` int(11) NOT NULL,
  `order_id` int(11) NOT NULL,
  `courier_name` varchar(80) NOT NULL DEFAULT 'Kurir PreLoved',
  `tracking_code` varchar(80) NOT NULL,
  `status` enum('WAITING_PAYMENT','WAITING_PICKUP','IN_TRANSIT','DELIVERED') NOT NULL DEFAULT 'WAITING_PAYMENT'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `shipments`
--

INSERT INTO `shipments` (`id`, `order_id`, `courier_name`, `tracking_code`, `status`) VALUES
(1, 1, 'Kurir PreLoved', 'TMP-1', 'WAITING_PAYMENT'),
(2, 2, 'Kurir PreLoved', 'RESI-2-956', 'WAITING_PICKUP'),
(3, 3, 'Kurir PreLoved', 'RESI-3-404', 'WAITING_PICKUP'),
(4, 4, 'Kurir PreLoved', 'RESI-4-417', 'WAITING_PICKUP'),
(5, 5, 'Kurir PreLoved', 'RESI-5-337', 'DELIVERED'),
(6, 6, 'Kurir PreLoved', 'TMP-6', 'WAITING_PAYMENT'),
(7, 7, 'Kurir PreLoved', 'TMP-7', 'WAITING_PAYMENT'),
(8, 8, 'Kurir PreLoved', 'RESI-8-598', 'IN_TRANSIT'),
(9, 9, 'Kurir PreLoved', 'RESI-9-789', 'DELIVERED');

-- --------------------------------------------------------

--
-- Struktur dari tabel `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(120) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` enum('ADMIN','BUYER') NOT NULL DEFAULT 'BUYER',
  `address` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data untuk tabel `users`
--

INSERT INTO `users` (`id`, `name`, `email`, `password_hash`, `role`, `address`) VALUES
(1, 'Admin PreLoved', 'admin@preloved.test', 'admin123', 'ADMIN', 'Kantor Admin Bandung'),
(2, 'Budi Pembeli', 'buyer@preloved.test', 'buyer123', 'BUYER', 'Jl. Telekomunikasi No. 1, Bandung'),
(3, 'asep', 'asep@preloved.test', 'asep123', 'BUYER', 'Jl. Harapan Jaya, Pontianak');

--
-- Indexes for dumped tables
--

--
-- Indeks untuk tabel `cart_items`
--
ALTER TABLE `cart_items`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uq_user_product` (`user_id`,`product_id`),
  ADD KEY `product_id` (`product_id`);

--
-- Indeks untuk tabel `messages`
--
ALTER TABLE `messages`
  ADD PRIMARY KEY (`id`),
  ADD KEY `sender_id` (`sender_id`),
  ADD KEY `receiver_id` (`receiver_id`);

--
-- Indeks untuk tabel `orders`
--
ALTER TABLE `orders`
  ADD PRIMARY KEY (`id`),
  ADD KEY `buyer_id` (`buyer_id`);

--
-- Indeks untuk tabel `payments`
--
ALTER TABLE `payments`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `order_id` (`order_id`),
  ADD UNIQUE KEY `reference_code` (`reference_code`);

--
-- Indeks untuk tabel `products`
--
ALTER TABLE `products`
  ADD PRIMARY KEY (`id`);

--
-- Indeks untuk tabel `reports`
--
ALTER TABLE `reports`
  ADD PRIMARY KEY (`id`),
  ADD KEY `reporter_id` (`reporter_id`),
  ADD KEY `order_id` (`order_id`);

--
-- Indeks untuk tabel `shipments`
--
ALTER TABLE `shipments`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `order_id` (`order_id`),
  ADD UNIQUE KEY `tracking_code` (`tracking_code`);

--
-- Indeks untuk tabel `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT untuk tabel yang dibuang
--

--
-- AUTO_INCREMENT untuk tabel `cart_items`
--
ALTER TABLE `cart_items`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT untuk tabel `messages`
--
ALTER TABLE `messages`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT untuk tabel `orders`
--
ALTER TABLE `orders`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT untuk tabel `payments`
--
ALTER TABLE `payments`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT untuk tabel `products`
--
ALTER TABLE `products`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT untuk tabel `reports`
--
ALTER TABLE `reports`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT untuk tabel `shipments`
--
ALTER TABLE `shipments`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- AUTO_INCREMENT untuk tabel `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Ketidakleluasaan untuk tabel pelimpahan (Dumped Tables)
--

--
-- Ketidakleluasaan untuk tabel `cart_items`
--
ALTER TABLE `cart_items`
  ADD CONSTRAINT `cart_items_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `cart_items_ibfk_2` FOREIGN KEY (`product_id`) REFERENCES `products` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `messages`
--
ALTER TABLE `messages`
  ADD CONSTRAINT `messages_ibfk_1` FOREIGN KEY (`sender_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `messages_ibfk_2` FOREIGN KEY (`receiver_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `orders`
--
ALTER TABLE `orders`
  ADD CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`buyer_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `payments`
--
ALTER TABLE `payments`
  ADD CONSTRAINT `payments_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE CASCADE;

--
-- Ketidakleluasaan untuk tabel `reports`
--
ALTER TABLE `reports`
  ADD CONSTRAINT `reports_ibfk_1` FOREIGN KEY (`reporter_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `reports_ibfk_2` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON DELETE SET NULL;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: May 26, 2026 at 04:36 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `civicguard`
--

-- --------------------------------------------------------

--
-- Table structure for table `activity_log`
--

CREATE TABLE `activity_log` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `user_id` bigint(20) UNSIGNED NOT NULL,
  `action` varchar(64) NOT NULL,
  `metadata` longtext DEFAULT NULL CHECK (json_valid(`metadata`)),
  `timestamp` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- Table structure for table `center_status_updates`
--

CREATE TABLE `center_status_updates` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `center_id` bigint(20) UNSIGNED NOT NULL,
  `event_label` varchar(255) NOT NULL DEFAULT 'No active event',
  `available_item_ids` longtext DEFAULT NULL CHECK (json_valid(`available_item_ids`)),
  `notes` text DEFAULT NULL,
  `updated_by` bigint(20) UNSIGNED DEFAULT NULL,
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `center_status_updates`
--

INSERT INTO `center_status_updates` (`id`, `center_id`, `event_label`, `available_item_ids`, `notes`, `updated_by`, `updated_at`) VALUES
(1, 1, 'No active event', '[]', NULL, NULL, '2026-05-10 16:05:05'),
(2, 2, 'No active event', '[]', NULL, NULL, '2026-05-10 16:05:05'),
(3, 3, 'No active event', '[]', NULL, NULL, '2026-05-10 16:05:05'),
(4, 1, '\"Relief Good Operations\"', '[5, 4, 2]', NULL, NULL, '2026-05-11 04:40:34'),
(5, 1, 'No active event', '[6]', NULL, NULL, '2026-05-11 04:43:47'),
(6, 1, '\"gwapo andre\"', '[4, 1]', NULL, NULL, '2026-05-11 04:43:56'),
(7, 1, 'No active event', '[5, 4, 6, 2, 1, 3]', NULL, NULL, '2026-05-12 17:03:46'),
(8, 1, 'No active event', '[5]', NULL, NULL, '2026-05-13 02:14:04'),
(9, 1, 'No active event', '[]', NULL, NULL, '2026-05-14 16:28:58'),
(10, 1, 'No active event', '[]', NULL, NULL, '2026-05-14 16:29:22'),
(11, 4, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(12, 5, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(13, 6, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(14, 7, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(15, 8, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(16, 9, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(17, 10, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(18, 11, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(19, 12, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(20, 13, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(21, 14, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(22, 15, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(23, 16, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(24, 17, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(25, 18, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(26, 19, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(27, 20, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(28, 21, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(29, 22, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(30, 23, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(31, 24, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(32, 25, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(33, 26, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(34, 27, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(35, 28, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(36, 29, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(37, 30, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(38, 31, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(39, 32, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(40, 33, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(41, 34, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(42, 35, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(43, 36, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(44, 37, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(45, 38, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(46, 39, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(47, 40, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(48, 41, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(49, 42, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(50, 43, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(51, 44, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(52, 45, 'No active event', '[]', NULL, NULL, '2026-05-17 14:45:08'),
(53, 10, 'lol', '[8, 7]', NULL, NULL, '2026-05-25 12:43:24'),
(54, 6, 'lol', '[8, 7]', NULL, NULL, '2026-05-25 13:53:54');

-- --------------------------------------------------------

--
-- Table structure for table `evacuation_centers`
--

CREATE TABLE `evacuation_centers` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `name` varchar(255) NOT NULL,
  `address` varchar(500) NOT NULL,
  `user_id` bigint(20) UNSIGNED NOT NULL,
  `photo_path` varchar(500) DEFAULT NULL,
  `latitude` decimal(10,6) DEFAULT NULL,
  `longitude` decimal(10,6) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `evacuation_centers`
--

INSERT INTO `evacuation_centers` (`id`, `name`, `address`, `user_id`, `photo_path`, `latitude`, `longitude`, `created_at`) VALUES
(1, 'Lahug Elementary School', 'Salinas Drive, Lahug, Cebu City', 2, '/images/lahug_elem.jpg', 10.324833, 123.898274, '2026-05-07 13:04:41'),
(2, 'Mabolo National High School', 'A. Soriano Avenue, Mabolo, Cebu City', 3, '/images/mabolo.jpg', 10.313431, 123.914278, '2026-05-07 13:04:41'),
(3, 'Guadalupe Elementary School', 'V. Rama Avenue, Guadalupe, Cebu City', 4, '/images/guadalupe.jpg', 10.321441, 123.884544, '2026-05-07 13:04:41'),
(4, 'Adlaon Integrated School', 'Adlaon, Cebu City', 5, '/images/adlaon.jpg', 10.437037, 123.869471, '2026-05-17 14:45:08'),
(5, 'Agsungot Integrated School', 'Agsungot, Cebu City', 6, '/images/asungot.jpg', 10.434552, 123.911053, '2026-05-17 14:45:08'),
(6, 'Apas National High School', 'Omega St, Apas, Cebu City', 7, '/images/apas.jpg', 10.336502, 123.906107, '2026-05-17 14:45:08'),
(7, 'Babag Integrated School', 'Cebu Transcentral Hwy, Babag, Cebu City', 8, '/images/babag.jpg', 10.380046, 123.856203, '2026-05-17 14:45:08'),
(8, 'Binaliw Elementary School', 'Binaliw Rd, Binaliw, Cebu City', 9, '/images/binaliw.jpg', 10.424886, 123.916146, '2026-05-17 14:45:08'),
(9, 'Bonbon Barangay Hall', 'Bonbon, Cebu City', 10, '/images/bonbon.jpg', 10.367974, 123.832080, '2026-05-17 14:45:08'),
(10, 'Bulacao Barangay Hall', 'Cebu South Rd, Bulacao, Cebu City', 11, '/images/bulacao.jpg', 10.275413, 123.851352, '2026-05-17 14:45:08'),
(11, 'Day-as Barangay Hall', '1 Sikatuna St, Day-as, Cebu City', 12, '/images/dayas.jpg', 10.301756, 123.902125, '2026-05-17 14:45:08'),
(12, 'San Nicolas Elementary School', '54 Carlock St, Duljo Fatima, Cebu City', 13, '/images/duljo-fatima.jpg', 10.294934, 123.885775, '2026-05-17 14:45:08'),
(13, 'Ermita Sports Complex', 'Ermita Proper, Cebu City', 14, '/images/ermita.jpg', 10.291894, 123.896260, '2026-05-17 14:45:08'),
(14, 'Guba Elementary School', 'Guba, Cebu City', 15, '/images/guba.jpg', 10.425195, 123.890122, '2026-05-17 14:45:08'),
(15, 'Inayawan Elementary School', 'F. Jaca St, Inayawan, Cebu City', 16, '/images/inayawan.jpg', 10.276552, 123.857346, '2026-05-17 14:45:08'),
(16, 'Kamputhaw Barangay Hall', '15 N. Escario St, Kamputhaw, Cebu City', 17, '/images/kamputhaw.jpg', 10.318159, 123.897509, '2026-05-17 14:45:08'),
(17, 'Kasambagan Barangay Hall', '60 Pres. Roxas St, Kasambagan, Cebu City', 18, '/images/kasambagan.jpg', 10.324576, 123.910787, '2026-05-17 14:45:08'),
(18, 'Kinasang-an Barangay Sports Complex', '564 Cebu South Rd, Kinasang-an, Cebu City', 19, '/images/kinsangan.jpg', 10.282262, 123.859050, '2026-05-17 14:45:08'),
(19, 'Lusaran Barangay Hall', 'Lusaran, Cebu City', 20, '/images/lusaran.jpg', 10.490854, 123.891206, '2026-05-17 14:45:08'),
(20, 'Malubog Integrated School', 'Cebu Transcentral Hwy, Malubog, Cebu City', 21, '/images/malubog.jpg', 10.379493, 123.868862, '2026-05-17 14:45:08'),
(21, 'Mambaling Elementary School', 'Natalio B. Bacalso Ave, Mambaling, Cebu City', 22, '/images/mambaling.jpg', 10.290557, 123.875018, '2026-05-17 14:45:08'),
(22, 'Regino Mercado Elementary School', '39 Panganiban St, Pahina Central, Cebu City', 23, '/images/pahina-central.jpg', 10.297558, 123.892378, '2026-05-17 14:45:08'),
(23, 'Pamutan Barangay Hall', 'Pamutan, Cebu City', 24, '/images/pamutan.jpg', 10.337716, 123.841226, '2026-05-17 14:45:08'),
(24, 'Parian Barangay Hall', 'Sikatuna St, Parian, Cebu City', 25, '/images/parian.jpg', 10.299111, 123.903165, '2026-05-17 14:45:08'),
(25, 'Paril National High School', 'Purok Proper, Paril, Cebu City', 26, '/images/paril.jpg', 10.470290, 123.914601, '2026-05-17 14:45:08'),
(26, 'Poblacion Pardo Barangay Hall', 'Natalio B. Bacalso Ave, Pardo, Cebu City', 27, '/images/pardo.jpg', 10.279256, 123.855709, '2026-05-17 14:45:08'),
(27, 'Pulangbato Elementary School', 'Pundok, Pulangbato, Cebu City', 28, '/images/pulangbato.jpg', 10.397773, 123.915221, '2026-05-17 14:45:08'),
(28, 'Sibugay Integrated School', 'Pung-ol Sibugay, Cebu City', 29, '/images/sibugay.jpg', 10.400825, 123.851494, '2026-05-17 14:45:08'),
(29, 'Sambag I Barangay Hall', 'J. Alcantara St, Sambag 1, Cebu City', 30, '/images/sambag-1.jpg', 10.299181, 123.893474, '2026-05-17 14:45:08'),
(30, 'Sambag 2 Barangay Hall', 'Sambag 2, Cebu City', 31, '/images/sambag-2.jpg', 10.305468, 123.890517, '2026-05-17 14:45:08'),
(31, 'San Antonio Barangay Hall', 'Don Pedro Cui, San Antonio, Cebu City', 32, '/images/san-antonio.jpg', 10.302890, 123.899426, '2026-05-17 14:45:08'),
(32, 'San Jose Elementary School', 'Purok 4, San Jose, Cebu City', 33, '/images/san-jose.jpg', 10.379771, 123.913464, '2026-05-17 14:45:08'),
(33, 'San Roque Barangay Hall', 'Arellano Blvd, San Roque, Cebu City', 34, '/images/san-roque.jpg', 10.295185, 123.907812, '2026-05-17 14:45:08'),
(34, 'Sapangdaku Barangay Hall', 'Sapangdaku, Cebu City', 35, '/images/sapangdaku.jpg', 10.335038, 123.872679, '2026-05-17 14:45:08'),
(35, 'Sinsin Barangay Hall', 'Sinsin, Cebu City', 36, '/images/sinsin.jpg', 10.344894, 123.780933, '2026-05-17 14:45:08'),
(36, 'Sirao Integrated School', 'Langub-Sirao Rd, Sirao, Cebu City', 37, '/images/sirao.jpg', 10.416702, 123.870732, '2026-05-17 14:45:08'),
(37, 'Sto. Nino Barangay Hall', 'Legaspi St, Sto. Nino, Cebu City', 38, '/images/sto-nino.jpg', 10.295011, 123.902867, '2026-05-17 14:45:08'),
(38, 'T. Padilla Barangay Hall', 'T. Padilla, Cebu City', 39, '/images/t-padilla.jpg', 10.304228, 123.904244, '2026-05-17 14:45:08'),
(39, 'Tabunan Barangay Hall', 'Tabunan, Cebu City', 40, '/images/tabunan.jpg', 10.442512, 123.823278, '2026-05-17 14:45:08'),
(40, 'Tagba-o Elementary School', 'Tagba-o, Cebu City', 41, '/images/tagbao.jpg', 10.445520, 123.840117, '2026-05-17 14:45:08'),
(41, 'Talamban Elementary School', 'Gov. M. Cuenco Ave, Talamban, Cebu City', 42, '/images/talamban.jpg', 10.369715, 123.917373, '2026-05-17 14:45:08'),
(42, 'Tejero Elementary School', 'M. J. Cuenco Ave, Tejero, Cebu City', 43, '/images/tejero.jpg', 10.300779, 123.907218, '2026-05-17 14:45:08'),
(43, 'Tinago Barangay Hall', 'Tinago, Cebu City', 44, '/images/tinago.jpg', 10.296998, 123.908865, '2026-05-17 14:45:08'),
(44, 'Tisa II Elementary School', 'Francisco Llamas St, Tisa, Cebu City', 45, '/images/tisa.jpg', 10.298531, 123.869570, '2026-05-17 14:45:08'),
(45, 'Toong Integrated School', 'Toong, Cebu City', 46, '/images/toong.jpg', 10.310715, 123.824381, '2026-05-17 14:45:08');

-- --------------------------------------------------------

--
-- Table structure for table `evacuees`
--

CREATE TABLE `evacuees` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `full_name_enc` varchar(500) NOT NULL,
  `contact_enc` varchar(500) DEFAULT NULL,
  `user_id` bigint(20) UNSIGNED DEFAULT NULL,
  `photo_path` varchar(500) DEFAULT NULL,
  `evacuation_center_id` bigint(20) UNSIGNED NOT NULL,
  `notes` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `evacuees`
--

INSERT INTO `evacuees` (`id`, `full_name_enc`, `contact_enc`, `user_id`, `photo_path`, `evacuation_center_id`, `notes`, `created_at`) VALUES
(1, 'Charles Daragosa', '0922', 1, NULL, 1, NULL, '2026-05-15 14:37:19'),
(3, 'Andre Camasura', '0908979', 2, NULL, 1, NULL, '2026-05-17 04:51:43'),
(4, 'Mark Villagonzalo', '8768686', 2, NULL, 1, NULL, '2026-05-17 04:52:10'),
(5, 'lol', NULL, 42, NULL, 41, NULL, '2026-05-25 14:11:14'),
(6, 'lol23', NULL, 42, NULL, 41, NULL, '2026-05-25 14:11:19'),
(7, 'lol4', NULL, 42, NULL, 41, NULL, '2026-05-25 14:11:27');

-- --------------------------------------------------------

--
-- Table structure for table `inventory_items`
--

CREATE TABLE `inventory_items` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `name` varchar(255) NOT NULL,
  `category` varchar(64) NOT NULL,
  `unit` varchar(32) NOT NULL,
  `critical_threshold` int(11) NOT NULL,
  `low_threshold` int(11) NOT NULL,
  `stock_quantity` int(11) NOT NULL DEFAULT 0,
  `created_by_user_id` bigint(20) UNSIGNED DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `inventory_items`
--

INSERT INTO `inventory_items` (`id`, `name`, `category`, `unit`, `critical_threshold`, `low_threshold`, `stock_quantity`, `created_by_user_id`, `created_at`) VALUES
(7, 'Flashlight', 'non-food', 'boxes', 100, 200, 200, 1, '2026-05-17 14:57:15'),
(8, 'Blankets', 'non-food', 'Boxes', 250, 400, 600, 1, '2026-05-17 15:06:59');

-- --------------------------------------------------------

--
-- Table structure for table `supply_requests`
--

CREATE TABLE `supply_requests` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `requesting_user_id` bigint(20) UNSIGNED NOT NULL,
  `item_id` bigint(20) UNSIGNED DEFAULT NULL,
  `target_center_id` bigint(20) UNSIGNED DEFAULT NULL,
  `quantity` int(11) NOT NULL DEFAULT 0,
  `status` enum('pending','approved','partially_fulfilled','fulfilled','rejected') NOT NULL DEFAULT 'pending',
  `notes` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `supply_requests`
--

INSERT INTO `supply_requests` (`id`, `requesting_user_id`, `item_id`, `target_center_id`, `quantity`, `status`, `notes`, `created_at`) VALUES
(1, 3, NULL, NULL, 0, 'pending', '', '2026-05-15 00:35:52'),
(2, 2, NULL, NULL, 0, 'pending', '', '2026-05-15 01:55:22'),
(3, 2, NULL, NULL, 0, 'pending', 'No more blankets left', '2026-05-15 02:01:56'),
(4, 2, NULL, NULL, 0, 'pending', 'Need water, no supply almost.', '2026-05-15 02:30:58'),
(5, 2, NULL, NULL, 0, 'pending', 'please', '2026-05-15 15:02:12'),
(6, 2, 7, 1, 100, 'approved', 'Please bru we dyin our here', '2026-05-17 14:58:24'),
(7, 7, 7, 6, 1, 'pending', '', '2026-05-25 12:52:55');

-- --------------------------------------------------------

--
-- Table structure for table `transactions`
--

CREATE TABLE `transactions` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `direction` enum('outflow') NOT NULL,
  `item_id` bigint(20) UNSIGNED NOT NULL,
  `quantity` int(11) NOT NULL,
  `destination_id` bigint(20) UNSIGNED DEFAULT NULL,
  `created_by` text NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `notes` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Dumping data for table `transactions`
--

INSERT INTO `transactions` (`id`, `direction`, `item_id`, `quantity`, `destination_id`, `created_by`, `created_at`, `notes`) VALUES
(1, 'outflow', 7, 100, 2, 'Engr. Hanni P. Camasura', '2026-05-17 15:03:56', '');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` bigint(20) UNSIGNED NOT NULL,
  `username` varchar(64) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `display_name` varchar(128) NOT NULL,
  `role` enum('admin','barangay','staff') NOT NULL DEFAULT 'barangay',
  `latitude` decimal(10,6) DEFAULT NULL,
  `longitude` decimal(10,6) DEFAULT NULL,
  `zoom` int(11) DEFAULT NULL,
  `last_login_at` timestamp NULL DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `username`, `password_hash`, `display_name`, `role`, `latitude`, `longitude`, `zoom`, `last_login_at`) VALUES
(1, 'admin', 'changeme123', 'admin', 'admin', NULL, NULL, NULL, '2026-05-16 03:21:52'),
(2, 'brgy_lahug', 'changeme123', 'Brgy. Lahug', 'barangay', 10.324833, 123.898274, 15, '2026-05-16 04:12:02'),
(3, 'brgy_mabolo', 'changeme123', 'Brgy. Mabolo', 'barangay', 10.313431, 123.914278, 15, '2026-05-16 03:07:37'),
(4, 'brgy_guadalupe', 'changeme123', 'Brgy. Guadalupe', 'barangay', 10.321441, 123.884544, 15, '2026-05-15 01:29:55'),
(5, 'brgy_adlaon', 'changeme123', 'Brgy. Adlaon', 'barangay', 10.437037, 123.869471, 15, NULL),
(6, 'brgy_agsungot', 'changeme123', 'Brgy. Agsungot', 'barangay', 10.434552, 123.911053, 15, NULL),
(7, 'brgy_apas', 'changeme123', 'Brgy. Apas', 'barangay', 10.336502, 123.906107, 15, NULL),
(8, 'brgy_babag', 'changeme123', 'Brgy. Babag', 'barangay', 10.380046, 123.856203, 15, NULL),
(9, 'brgy_binaliw', 'changeme123', 'Brgy. Binaliw', 'barangay', 10.424886, 123.916146, 15, NULL),
(10, 'brgy_bonbon', 'changeme123', 'Brgy. Bonbon', 'barangay', 10.367974, 123.832080, 15, NULL),
(11, 'brgy_bulacao', 'changeme123', 'Brgy. Bulacao', 'barangay', 10.275413, 123.851352, 15, NULL),
(12, 'brgy_dayas', 'changeme123', 'Brgy. Day-as', 'barangay', 10.301756, 123.902125, 15, NULL),
(13, 'brgy_duljo_fatima', 'changeme123', 'Brgy. Duljo Fatima', 'barangay', 10.294934, 123.885775, 15, NULL),
(14, 'brgy_ermita', 'changeme123', 'Brgy. Ermita', 'barangay', 10.291894, 123.896260, 15, NULL),
(15, 'brgy_guba', 'changeme123', 'Brgy. Guba', 'barangay', 10.425195, 123.890122, 15, NULL),
(16, 'brgy_inayawan', 'changeme123', 'Brgy. Inayawan', 'barangay', 10.276552, 123.857346, 15, NULL),
(17, 'brgy_kamputhaw', 'changeme123', 'Brgy. Kamputhaw', 'barangay', 10.318159, 123.897509, 15, NULL),
(18, 'brgy_kasambagan', 'changeme123', 'Brgy. Kasambagan', 'barangay', 10.324576, 123.910787, 15, NULL),
(19, 'brgy_kinasangan', 'changeme123', 'Brgy. Kinasang-an', 'barangay', 10.282262, 123.859050, 15, NULL),
(20, 'brgy_lusaran', 'changeme123', 'Brgy. Lusaran', 'barangay', 10.490854, 123.891206, 15, NULL),
(21, 'brgy_malubog', 'changeme123', 'Brgy. Malubog', 'barangay', 10.379493, 123.868862, 15, NULL),
(22, 'brgy_mambaling', 'changeme123', 'Brgy. Mambaling', 'barangay', 10.290557, 123.875018, 15, NULL),
(23, 'brgy_pahina_central', 'changeme123', 'Brgy. Pahina Central', 'barangay', 10.297558, 123.892378, 15, NULL),
(24, 'brgy_pamutan', 'changeme123', 'Brgy. Pamutan', 'barangay', 10.337716, 123.841226, 15, NULL),
(25, 'brgy_parian', 'changeme123', 'Brgy. Parian', 'barangay', 10.299111, 123.903165, 15, NULL),
(26, 'brgy_paril', 'changeme123', 'Brgy. Paril', 'barangay', 10.470290, 123.914601, 15, NULL),
(27, 'brgy_poblacion_pardo', 'changeme123', 'Brgy. Poblacion Pardo', 'barangay', 10.279256, 123.855709, 15, NULL),
(28, 'brgy_pulangbato', 'changeme123', 'Brgy. Pulangbato', 'barangay', 10.397773, 123.915221, 15, NULL),
(29, 'brgy_pungol_sibugay', 'changeme123', 'Brgy. Pung-ol Sibugay', 'barangay', 10.400825, 123.851494, 15, NULL),
(30, 'brgy_sambag1', 'changeme123', 'Brgy. Sambag 1', 'barangay', 10.299181, 123.893474, 15, NULL),
(31, 'brgy_sambag2', 'changeme123', 'Brgy. Sambag 2', 'barangay', 10.305468, 123.890517, 15, NULL),
(32, 'brgy_san_antonio', 'changeme123', 'Brgy. San Antonio', 'barangay', 10.302890, 123.899426, 15, NULL),
(33, 'brgy_san_jose', 'changeme123', 'Brgy. San Jose', 'barangay', 10.379771, 123.913464, 15, NULL),
(34, 'brgy_san_roque', 'changeme123', 'Brgy. San Roque', 'barangay', 10.295185, 123.907812, 15, NULL),
(35, 'brgy_sapangdaku', 'changeme123', 'Brgy. Sapangdaku', 'barangay', 10.335038, 123.872679, 15, NULL),
(36, 'brgy_sinsin', 'changeme123', 'Brgy. Sinsin', 'barangay', 10.344894, 123.780933, 15, NULL),
(37, 'brgy_sirao', 'changeme123', 'Brgy. Sirao', 'barangay', 10.416702, 123.870732, 15, NULL),
(38, 'brgy_sto_nino', 'changeme123', 'Brgy. Sto. Nino', 'barangay', 10.295011, 123.902867, 15, NULL),
(39, 'brgy_t_padilla', 'changeme123', 'Brgy. T. Padilla', 'barangay', 10.304228, 123.904244, 15, NULL),
(40, 'brgy_tabunan', 'changeme123', 'Brgy. Tabunan', 'barangay', 10.442512, 123.823278, 15, NULL),
(41, 'brgy_tagbao', 'changeme123', 'Brgy. Tagba-o', 'barangay', 10.445520, 123.840117, 15, NULL),
(42, 'brgy_talamban', 'changeme123', 'Brgy. Talamban', 'barangay', 10.369715, 123.917373, 15, NULL),
(43, 'brgy_tejero', 'changeme123', 'Brgy. Tejero', 'barangay', 10.300779, 123.907218, 15, NULL),
(44, 'brgy_tinago', 'changeme123', 'Brgy. Tinago', 'barangay', 10.296998, 123.908865, 15, NULL),
(45, 'brgy_tisa', 'changeme123', 'Brgy. Tisa', 'barangay', 10.298531, 123.869570, 15, NULL),
(46, 'brgy_toong', 'changeme123', 'Brgy. Toong', 'barangay', 10.310715, 123.824381, 15, NULL);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `activity_log`
--
ALTER TABLE `activity_log`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_user_time` (`user_id`,`timestamp`);

--
-- Indexes for table `center_status_updates`
--
ALTER TABLE `center_status_updates`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_center_time` (`center_id`,`updated_at`),
  ADD KEY `csu_user_fk` (`updated_by`);

--
-- Indexes for table `evacuation_centers`
--
ALTER TABLE `evacuation_centers`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_barangay_id` (`user_id`);

--
-- Indexes for table `evacuees`
--
ALTER TABLE `evacuees`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_status_center` (`evacuation_center_id`),
  ADD KEY `idx_created` (`created_at`),
  ADD KEY `idx_barangay_id` (`user_id`);

--
-- Indexes for table `inventory_items`
--
ALTER TABLE `inventory_items`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_category` (`category`),
  ADD KEY `fk_inventory_items_user` (`created_by_user_id`);

--
-- Indexes for table `supply_requests`
--
ALTER TABLE `supply_requests`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_status_created` (`status`,`created_at`),
  ADD KEY `fk_sr_user` (`requesting_user_id`),
  ADD KEY `fk_sr_item` (`item_id`),
  ADD KEY `fk_sr_center` (`target_center_id`);

--
-- Indexes for table `transactions`
--
ALTER TABLE `transactions`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_warehouse_date` (`created_at`),
  ADD KEY `idx_item_date` (`item_id`,`created_at`),
  ADD KEY `destination_center_id` (`destination_id`),
  ADD KEY `created_by` (`created_by`(768));

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `activity_log`
--
ALTER TABLE `activity_log`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `center_status_updates`
--
ALTER TABLE `center_status_updates`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=55;

--
-- AUTO_INCREMENT for table `evacuation_centers`
--
ALTER TABLE `evacuation_centers`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=46;

--
-- AUTO_INCREMENT for table `evacuees`
--
ALTER TABLE `evacuees`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `inventory_items`
--
ALTER TABLE `inventory_items`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `supply_requests`
--
ALTER TABLE `supply_requests`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `transactions`
--
ALTER TABLE `transactions`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=47;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `activity_log`
--
ALTER TABLE `activity_log`
  ADD CONSTRAINT `activity_log_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`);

--
-- Constraints for table `center_status_updates`
--
ALTER TABLE `center_status_updates`
  ADD CONSTRAINT `csu_center_fk` FOREIGN KEY (`center_id`) REFERENCES `evacuation_centers` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `csu_user_fk` FOREIGN KEY (`updated_by`) REFERENCES `users` (`id`) ON DELETE SET NULL;

--
-- Constraints for table `evacuation_centers`
--
ALTER TABLE `evacuation_centers`
  ADD CONSTRAINT `fk_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `evacuees`
--
ALTER TABLE `evacuees`
  ADD CONSTRAINT `evacuees_ibfk_1` FOREIGN KEY (`evacuation_center_id`) REFERENCES `evacuation_centers` (`id`),
  ADD CONSTRAINT `fk_userID` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Constraints for table `inventory_items`
--
ALTER TABLE `inventory_items`
  ADD CONSTRAINT `fk_inventory_items_user` FOREIGN KEY (`created_by_user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `supply_requests`
--
ALTER TABLE `supply_requests`
  ADD CONSTRAINT `fk_sr_center` FOREIGN KEY (`target_center_id`) REFERENCES `evacuation_centers` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `fk_sr_item` FOREIGN KEY (`item_id`) REFERENCES `inventory_items` (`id`) ON DELETE SET NULL,
  ADD CONSTRAINT `fk_sr_user` FOREIGN KEY (`requesting_user_id`) REFERENCES `users` (`id`);

--
-- Constraints for table `transactions`
--
ALTER TABLE `transactions`
  ADD CONSTRAINT `transactions_ibfk_1` FOREIGN KEY (`item_id`) REFERENCES `inventory_items` (`id`),
  ADD CONSTRAINT `transactions_ibfk_3` FOREIGN KEY (`destination_id`) REFERENCES `users` (`id`) ON DELETE SET NULL;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

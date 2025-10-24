-- phpMyAdmin SQL Dump
-- version 4.8.5
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Jan 13, 2025 at 05:17 PM
-- Server version: 10.1.38-MariaDB
-- PHP Version: 5.6.40

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
SET AUTOCOMMIT = 0;
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `sporton`
--

-- --------------------------------------------------------

--
-- Table structure for table `tbl_admin`
--

CREATE TABLE `tbl_admin` (
  `admin_id` int(11) NOT NULL,
  `admin_email` varchar(155) DEFAULT NULL,
  `admin_password` varchar(255) DEFAULT NULL,
  `admin_token` varchar(255) DEFAULT NULL,
  `admin_token_expire` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `tbl_admin`
--

INSERT INTO `tbl_admin` (`admin_id`, `admin_email`, `admin_password`, `admin_token`, `admin_token_expire`) VALUES
(1, 'admin@admin.com', 'c93ccd78b2076528346216b3b2f701e6', NULL, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `tbl_configurations`
--

CREATE TABLE `tbl_configurations` (
  `id` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- --------------------------------------------------------

--
-- Table structure for table `tbl_devices`
--

CREATE TABLE `tbl_devices` (
  `device_id` int(11) NOT NULL,
  `device_token` varchar(255) DEFAULT NULL,
  `device_user_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `tbl_devices`
--

INSERT INTO `tbl_devices` (`device_id`, `device_token`, `device_user_id`) VALUES
(2, '123456', 1);

-- --------------------------------------------------------

--
-- Table structure for table `tbl_email_templates`
--

CREATE TABLE `tbl_email_templates` (
  `id` int(11) NOT NULL,
  `etpl_slug` varchar(155) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- --------------------------------------------------------

--
-- Table structure for table `tbl_events`
--

CREATE TABLE `tbl_events` (
  `event_id` int(11) NOT NULL,
  `event_title` varchar(255) DEFAULT NULL,
  `event_sports_category_id` int(11) DEFAULT NULL,
  `event_location` varchar(255) DEFAULT NULL,
  `event_date_added` datetime DEFAULT NULL,
  `event_start_date` datetime DEFAULT NULL,
  `event_end_date` datetime DEFAULT NULL,
  `event_user_id` int(11) DEFAULT NULL,
  `event_status` varchar(255) DEFAULT '1',
  `event_latitude` varchar(155) NOT NULL,
  `event_longitude` varchar(155) NOT NULL,
  `event_rating_date` varchar(155) NOT NULL,
  `event_privacy` varchar(155) NOT NULL,
  `event_gender` varchar(155) NOT NULL,
  `event_minimum_skills` varchar(155) NOT NULL,
  `event_players` varchar(155) NOT NULL,
  `event_price` int(11) NOT NULL,
  `event_description` varchar(255) DEFAULT NULL,
  `event_image` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `tbl_events`
--

INSERT INTO `tbl_events` (`event_id`, `event_title`, `event_sports_category_id`, `event_location`, `event_date_added`, `event_start_date`, `event_end_date`, `event_user_id`, `event_status`, `event_latitude`, `event_longitude`, `event_rating_date`, `event_privacy`, `event_gender`, `event_minimum_skills`, `event_players`, `event_price`, `event_description`, `event_image`) VALUES
(1, 'Test Event', 1, 'Indonesia', NULL, '2025-01-15 23:13:00', '2025-01-17 23:13:00', 1, '1', '0', '0', '', 'Public', '3', '', '1', 0, 'Event Description', '');

-- --------------------------------------------------------

--
-- Table structure for table `tbl_event_message`
--

CREATE TABLE `tbl_event_message` (
  `id` int(11) NOT NULL,
  `event_message_user_id` int(11) DEFAULT NULL,
  `event_message_event_id` varchar(255) DEFAULT NULL,
  `event_message_description` varchar(255) DEFAULT NULL,
  `event_message_create_user_time` datetime DEFAULT NULL,
  `event_message_date_added` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- --------------------------------------------------------

--
-- Table structure for table `tbl_event_to_users`
--

CREATE TABLE `tbl_event_to_users` (
  `id` int(11) NOT NULL,
  `evnt_user_id` int(11) DEFAULT NULL,
  `evnt_event_id` int(11) DEFAULT NULL,
  `evnt_type` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `tbl_event_to_users`
--

INSERT INTO `tbl_event_to_users` (`id`, `evnt_user_id`, `evnt_event_id`, `evnt_type`) VALUES
(1, 1, 1, 1);

-- --------------------------------------------------------

--
-- Table structure for table `tbl_friends`
--

CREATE TABLE `tbl_friends` (
  `friend_id` int(11) NOT NULL,
  `friend_from_request` int(11) DEFAULT NULL,
  `friend_to_request` int(11) DEFAULT NULL,
  `friend_request_status` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- --------------------------------------------------------

--
-- Table structure for table `tbl_mobile_pages`
--

CREATE TABLE `tbl_mobile_pages` (
  `id` int(11) NOT NULL,
  `page_slug` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- --------------------------------------------------------

--
-- Table structure for table `tbl_rmpassword`
--

CREATE TABLE `tbl_rmpassword` (
  `rmpassword_id` int(11) NOT NULL,
  `rmpassword_token` varchar(255) DEFAULT NULL,
  `rmpassword_expire` datetime DEFAULT NULL,
  `rmpassword_user_id` int(11) DEFAULT NULL,
  `rmpassword_user_type` int(11) DEFAULT NULL,
  `rmpassword_browser` varchar(155) DEFAULT NULL,
  `rmpassword_ip` varchar(155) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

-- --------------------------------------------------------

--
-- Table structure for table `tbl_save_events`
--

CREATE TABLE `tbl_save_events` (
  `save_event_id` int(11) NOT NULL,
  `save_events_user_id` int(11) DEFAULT NULL,
  `save_events_event_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `tbl_save_events`
--

INSERT INTO `tbl_save_events` (`save_event_id`, `save_events_user_id`, `save_events_event_id`) VALUES
(1, 1, 1);

-- --------------------------------------------------------

--
-- Table structure for table `tbl_sports_category`
--

CREATE TABLE `tbl_sports_category` (
  `category_id` int(11) NOT NULL,
  `category_name` varchar(255) DEFAULT NULL,
  `category_status` int(11) DEFAULT NULL,
  `category_icon` varchar(155) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `tbl_sports_category`
--

INSERT INTO `tbl_sports_category` (`category_id`, `category_name`, `category_status`, `category_icon`) VALUES
(1, 'Category 1', 1, NULL),
(2, 'Category 2', 1, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `tbl_users`
--

CREATE TABLE `tbl_users` (
  `user_id` int(11) NOT NULL,
  `user_name` varchar(155) DEFAULT NULL,
  `user_email` varchar(155) DEFAULT NULL,
  `user_added` datetime DEFAULT NULL,
  `user_login_name` varchar(155) DEFAULT NULL,
  `user_password` varchar(155) DEFAULT NULL,
  `user_active_status` int(11) DEFAULT NULL,
  `user_sex` varchar(55) DEFAULT NULL,
  `user_dob` varchar(155) DEFAULT NULL,
  `user_about` varchar(155) DEFAULT NULL,
  `user_sports` varchar(155) DEFAULT NULL,
  `user_image` varchar(255) DEFAULT NULL,
  `user_location` varchar(155) NOT NULL,
  `user_notification` int(11) DEFAULT NULL,
  `user_token` varchar(155) NOT NULL,
  `user_social_login` int(11) DEFAULT NULL,
  `user_status` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `tbl_users`
--

INSERT INTO `tbl_users` (`user_id`, `user_name`, `user_email`, `user_added`, `user_login_name`, `user_password`, `user_active_status`, `user_sex`, `user_dob`, `user_about`, `user_sports`, `user_image`, `user_location`, `user_notification`, `user_token`, `user_social_login`, `user_status`) VALUES
(1, 'user full name', 'user@user.com', '2025-01-09 00:00:00', 'user', 'b5b73fae0d87d8b4e2573105f8fbe7bc', 1, 'male', NULL, NULL, NULL, NULL, '', 0, '', NULL, 1);

-- --------------------------------------------------------

--
-- Table structure for table `tbl_user_notification`
--

CREATE TABLE `tbl_user_notification` (
  `notification_id` int(11) NOT NULL,
  `notification_type` varchar(155) DEFAULT NULL,
  `notification_message` varchar(255) DEFAULT NULL,
  `notification_type_id` int(11) DEFAULT NULL,
  `notification_send_by_id` int(11) DEFAULT NULL,
  `notification_read_status` int(11) DEFAULT NULL,
  `notification_user_id` int(11) DEFAULT NULL,
  `notification_date_effective` datetime DEFAULT NULL,
  `notification_date_added` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Dumping data for table `tbl_user_notification`
--

INSERT INTO `tbl_user_notification` (`notification_id`, `notification_type`, `notification_message`, `notification_type_id`, `notification_send_by_id`, `notification_read_status`, `notification_user_id`, `notification_date_effective`, `notification_date_added`) VALUES
(1, 'event_invite', 'user full name has invited you to a new event.', 1, 1, NULL, 0, '2025-01-13 23:13:24', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `tbl_user_rating`
--

CREATE TABLE `tbl_user_rating` (
  `rating_id` int(11) NOT NULL,
  `rating_for_user_id` int(11) DEFAULT NULL,
  `rating_by_user_id` int(11) DEFAULT NULL,
  `rating_comment` varchar(255) DEFAULT NULL,
  `skill_rate` int(11) DEFAULT NULL,
  `sportmanship_rate` int(11) DEFAULT NULL,
  `reliability_rate` int(11) DEFAULT NULL,
  `rating_added` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8;

--
-- Indexes for dumped tables
--

--
-- Indexes for table `tbl_admin`
--
ALTER TABLE `tbl_admin`
  ADD PRIMARY KEY (`admin_id`);

--
-- Indexes for table `tbl_configurations`
--
ALTER TABLE `tbl_configurations`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `tbl_devices`
--
ALTER TABLE `tbl_devices`
  ADD PRIMARY KEY (`device_id`);

--
-- Indexes for table `tbl_email_templates`
--
ALTER TABLE `tbl_email_templates`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `tbl_events`
--
ALTER TABLE `tbl_events`
  ADD PRIMARY KEY (`event_id`);

--
-- Indexes for table `tbl_event_message`
--
ALTER TABLE `tbl_event_message`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `tbl_event_to_users`
--
ALTER TABLE `tbl_event_to_users`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `tbl_friends`
--
ALTER TABLE `tbl_friends`
  ADD PRIMARY KEY (`friend_id`);

--
-- Indexes for table `tbl_mobile_pages`
--
ALTER TABLE `tbl_mobile_pages`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `tbl_rmpassword`
--
ALTER TABLE `tbl_rmpassword`
  ADD PRIMARY KEY (`rmpassword_id`);

--
-- Indexes for table `tbl_save_events`
--
ALTER TABLE `tbl_save_events`
  ADD PRIMARY KEY (`save_event_id`);

--
-- Indexes for table `tbl_sports_category`
--
ALTER TABLE `tbl_sports_category`
  ADD PRIMARY KEY (`category_id`);

--
-- Indexes for table `tbl_users`
--
ALTER TABLE `tbl_users`
  ADD PRIMARY KEY (`user_id`);

--
-- Indexes for table `tbl_user_notification`
--
ALTER TABLE `tbl_user_notification`
  ADD PRIMARY KEY (`notification_id`);

--
-- Indexes for table `tbl_user_rating`
--
ALTER TABLE `tbl_user_rating`
  ADD PRIMARY KEY (`rating_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `tbl_admin`
--
ALTER TABLE `tbl_admin`
  MODIFY `admin_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `tbl_configurations`
--
ALTER TABLE `tbl_configurations`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `tbl_devices`
--
ALTER TABLE `tbl_devices`
  MODIFY `device_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `tbl_email_templates`
--
ALTER TABLE `tbl_email_templates`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `tbl_events`
--
ALTER TABLE `tbl_events`
  MODIFY `event_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `tbl_event_message`
--
ALTER TABLE `tbl_event_message`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `tbl_event_to_users`
--
ALTER TABLE `tbl_event_to_users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `tbl_friends`
--
ALTER TABLE `tbl_friends`
  MODIFY `friend_id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `tbl_mobile_pages`
--
ALTER TABLE `tbl_mobile_pages`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `tbl_rmpassword`
--
ALTER TABLE `tbl_rmpassword`
  MODIFY `rmpassword_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `tbl_save_events`
--
ALTER TABLE `tbl_save_events`
  MODIFY `save_event_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `tbl_sports_category`
--
ALTER TABLE `tbl_sports_category`
  MODIFY `category_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `tbl_users`
--
ALTER TABLE `tbl_users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT for table `tbl_user_notification`
--
ALTER TABLE `tbl_user_notification`
  MODIFY `notification_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `tbl_user_rating`
--
ALTER TABLE `tbl_user_rating`
  MODIFY `rating_id` int(11) NOT NULL AUTO_INCREMENT;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;

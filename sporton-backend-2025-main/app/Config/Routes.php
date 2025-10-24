<?php

use CodeIgniter\Router\RouteCollection;

/**
 * @var RouteCollection $routes
 */
$routes->get('/', 'Home::index');


$routes->group('admin', function($routes) {
	$routes->get('auth/login', 'Admin\Auth::login');
	$routes->post('auth/login', 'Admin\Auth::login');
	$routes->get('auth/forgotPassword', 'Admin\Auth::forgotPassword');
	$routes->post('auth/forgotPassword', 'Admin\Auth::forgotPassword');
	$routes->get('auth/resetPassword/(:any)', 'Admin\Auth::resetPassword/$1');
	$routes->post('auth/resetPassword/(:any)', 'Admin\Auth::resetPassword/$1');
	$routes->get('profile/dashboard', 'Admin\Profile::dashboard');
	$routes->get('profile/edit_profile', 'Admin\Profile::edit_profile');
	$routes->post('profile/edit_profile', 'Admin\Profile::edit_profile');
	$routes->get('profile/change_password', 'Admin\Profile::change_password');
	$routes->post('profile/change_password', 'Admin\Profile::change_password');
	$routes->get('profile/logout', 'Admin\Profile::logout');
	$routes->get('event/categories', 'Admin\Event::categories');
	$routes->get('event/add_category', 'Admin\Event::add_category');
	$routes->post('event/add_category', 'Admin\Event::add_category');
	$routes->get('event/edit_category/(:any)', 'Admin\Event::edit_category/$1');
	$routes->post('event/edit_category/(:any)', 'Admin\Event::edit_category/$1');
	$routes->get('event/events', 'Admin\Event::events');
	$routes->get('event/delete_event/(:any)', 'Admin\Event::delete_event/$1');
	$routes->get('event/edit_event/(:any)', 'Admin\Event::edit_event/$1');
	$routes->post('event/edit_event/(:any)', 'Admin\Event::edit_event/$1');
	$routes->get('manager/edit_settings', 'Admin\Manager::edit_settings');
	$routes->post('manager/edit_settings', 'Admin\Manager::edit_settings');
	$routes->get('manager/email_templates', 'Admin\Manager::email_templates');
	$routes->get('manager/edit_email_template/(:any)', 'Admin\Manager::edit_email_template/$1');
	$routes->post('manager/edit_email_template/(:any)', 'Admin\Manager::edit_email_template/$1');
	$routes->get('manager/edit_mobile_pages', 'Admin\Manager::edit_mobile_pages');
	$routes->post('manager/edit_mobile_pages', 'Admin\Manager::edit_mobile_pages');
});

$routes->group('mobile', function($routes) {
	$routes->get('test_connection', 'Mobile::test_connection');
	$routes->post('login', 'Mobile::login');
	$routes->post('logout', 'Mobile::logout');
	$routes->post('forgot_password', 'Mobile::forgot_password');
	$routes->post('change_password', 'Mobile::change_password');
	$routes->post('update_user', 'Mobile::update_user');
	$routes->post('user_settings', 'Mobile::user_settings');
	$routes->post('register', 'Mobile::register');
	$routes->post('register_facebook', 'Mobile::register_facebook');
	$routes->post('sports_categories', 'Mobile::sports_categories');
	$routes->post('create_event', 'Mobile::create_event');
	$routes->post('update_event', 'Mobile::update_event');
	$routes->post('get_event_detail', 'Mobile::get_event_detail');
	$routes->post('cancel_user_event', 'Mobile::cancel_user_event');
	$routes->post('get_page', 'Mobile::get_page');
	$routes->post('get_user', 'Mobile::get_user');
	$routes->post('public_profile', 'Mobile::public_profile');
	$routes->post('personal_profile', 'Mobile::personal_profile');
	$routes->post('user_friend_list', 'Mobile::user_friend_list');
	$routes->post('get_events', 'Mobile::get_events');
	$routes->post('save_user_event', 'Mobile::save_user_event');
	$routes->post('save_event_message', 'Mobile::save_event_message');
	$routes->post('send_friend_request', 'Mobile::send_friend_request');
	$routes->post('remove_friend', 'Mobile::remove_friend');
	$routes->post('friend_requests', 'Mobile::friend_requests');
	$routes->post('update_friend_request', 'Mobile::update_friend_request');
	$routes->post('add_event_participation', 'Mobile::add_event_participation');
	$routes->post('get_notifications', 'Mobile::get_notifications');
	$routes->post('get_user_friends', 'Mobile::get_user_friends');
	$routes->post('share_event_with_friends', 'Mobile::share_event_with_friends');
	$routes->post('save_user_rating', 'Mobile::save_user_rating');
	$routes->post('get_rating_list', 'Mobile::get_rating_list');
	$routes->post('get_rating_detail', 'Mobile::get_rating_detail');
	$routes->get('get_user_id_by_email', 'Mobile::get_user_id_by_email');
	$routes->get('get_email_by_user_id', 'Mobile::get_email_by_user_id');
	$routes->get('verify', 'Mobile::verify');
});

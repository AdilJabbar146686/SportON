<?php

namespace App\Controllers\Admin;

use App\Controllers\BaseController;
use App\Models\Admin\EventModel;

class Event extends BaseController
{

	protected $eventModel;
	protected $session;

	public function __construct()
	{
		$this->eventModel = new EventModel();
		$this->session = \Config\Services::session();
		$logged_in = $this->session->get('logged_in');
		if (!$this->session->has('admin_id') || $logged_in == false) {
			return redirect()->to(base_url() . 'admin/auth/login');
		}
	}

	function categories()
	{
		$data['categories'] = $this->eventModel->findAllCategories();
		$data['pagePath'] = 'Admin/Event/categories';
		$data['pageJSPath'] = 'Admin/Elements/js/datatable';
		return view('Admin/Layouts/admin', $data);
	}

	function add_category()
	{
		if ($this->request->getMethod() == 'post') {
			$validation = \Config\Services::validation();
			$validation->setRules([
				'category_name' => 'trim|required',
				'category_status' => 'trim|required'
			]);
			/*$validation->setErrorDelimiters(
				'<div class="alert alert-danger alert-dismissable">
					<i class="fa fa-ban"></i>
					<button aria-hidden="true" data-dismiss="alert" class="close" type="button">&#10006</button>
					<b>Error!</b>',
				'</div>'
			);*/
			if ($validation->withRequest($this->request)->run()) {
				$post = $this->request->getPost();
				$update = [
					'category_name' => $post['category_name'],
					'category_status' => intval($post['category_status'])
				];
				if ($this->eventModel->addUpdateCategory(0, $update)) {
					$this->session->setFlashdata('success', "Category has been added successfully.");
					return redirect()->to(base_url() . 'admin/event/categories');
				}
				$this->session->setFlashdata('error', 'Error occur! Please try again.');
				return redirect()->to(base_url() . 'admin/event/categories');
			}
		}
		$data['pagePath'] = 'Admin/Event/add_category';
		return view('Admin/Layouts/admin', $data);
	}

	function edit_category($cat_id)
	{
		if (strlen($cat_id) < 10) {
			$this->session->setFlashdata('error', 'Invalid Link! Please try again.');
			return redirect()->to(base_url() . 'admin/event/categories');
		}
		$cat_id = convert_uudecode(base64_decode($cat_id));
		$category = $this->eventModel->getCategoryById($cat_id);
		if (!isset($category->category_id)) {
			$this->session->setFlashdata('error', 'Invalid Link! Please try again.');
			return redirect()->to(base_url() . 'admin/event/categories');
		}
		if ($this->request->getMethod() == 'post') {
			$validation = \Config\Services::validation();
			$validation->setRules([
				'category_name' => 'trim|required',
				'category_status' => 'trim|required'
			]);
			/*$validation->setErrorDelimiters(
				'<div class="alert alert-danger alert-dismissable">
					<i class="fa fa-ban"></i>
					<button aria-hidden="true" data-dismiss="alert" class="close" type="button">&#10006</button>
					<b>Error!</b>',
				'</div>'
			);*/
			if ($validation->withRequest($this->request)->run()) {
				$post = $this->request->getPost();
				$update = [
					'category_name' => $post['category_name'],
					'category_status' => intval($post['category_status'])
				];
				if ($this->eventModel->addUpdateCategory($cat_id, $update)) {
					$this->session->setFlashdata('success', "Category has been updated successfully.");
					return redirect()->to(base_url() . 'admin/event/categories');
				}
				$this->session->setFlashdata('error', 'Error occur! Please try again.');
				return redirect()->to(base_url() . 'admin/event/categories');
			}
		}
		$data['category'] = $category;
		$data['pagePath'] = 'Admin/Event/edit_category';
		return view('Admin/Layouts/admin', $data);
	}

	function events()
	{
		$data['events'] = $this->eventModel->findAllEvents();
		$data['pagePath'] = 'Admin/Event/events';
		$data['pageJSPath'] = 'Admin/Elements/js/datatable';
		return view('Admin/Layouts/admin', $data);
	}

	function delete_event($event_id)
	{
		if (strlen($event_id) < 10) {
			$this->session->setFlashdata('error', 'Invalid Link! Please try again.');
			return redirect()->to(base_url() . 'admin/event/events');
		}
		$event_id = convert_uudecode(base64_decode($event_id));
		if (!$this->eventModel->deleteEvent($event_id)) {
			$this->session->setFlashdata('error', 'Error occur! Please try again.');
			return redirect()->to(base_url() . 'admin/event/events');
		}
		$this->session->setFlashdata('success', 'Event deleted successfully.');
		return redirect()->to(base_url() . 'admin/event/events');
	}

	function edit_event($event_id)
	{
		if (strlen($event_id) < 10) {
			$this->session->setFlashdata('error', 'Invalid Link! Please try again.');
			return redirect()->to(base_url() . 'admin/event/events');
		}
		$cat_id = convert_uudecode(base64_decode($cat_id));
		$category = $this->eventModel->getCategoryById($cat_id);
		if (!isset($category->category_id)) {
			$this->session->setFlashdata('error', 'Invalid Link! Please try again.');
			return redirect()->to(base_url() . 'admin/event/events');
		}
		if ($this->request->getMethod() == 'post') {
			$validation = \Config\Services::validation();
			$validation->setRules([
				'category_name' => 'trim|required',
				'category_status' => 'trim|required'
			]);
			/*$validation->setErrorDelimiters(
				'<div class="alert alert-danger alert-dismissable">
					<i class="fa fa-ban"></i>
					<button aria-hidden="true" data-dismiss="alert" class="close" type="button">&#10006</button>
					<b>Error!</b>',
				'</div>'
			);*/
			if ($validation->withRequest($this->request)->run()) {
				if (!empty($_FILES['page_image']['name']) && $_FILES['page_image']['error'] == 0) {
					$image_name = $this->uploadImage($_FILES, 200, 350);
					if (empty($image_name)) {
						$this->session->setFlashdata('error', 'Error in image uploading! Please try again.');
						return redirect()->to(base_url() . 'admin/event/edit_event/' . base64_encode(convert_uuencode($page_id)));
					}
				}
				$post = $this->request->getPost();
				$event = [
					'event_sports_category_id' => intval($post['category_id']),
					'event_title' => $post['event_title'],
					'event_description' => $post['event_description'],
					'event_image' => $image_name,
					'event_location' => $post['event_location'],
					//'event_start_date' => $post['event_start_date'],
					//'event_end_date' => $post['event_end_date'],
					'event_privacy' => $post['event_privacy'],
					'event_gender' => intval($post['event_gender']),
					'event_minimum_skills' => $post['event_minimum_skills'],
					'event_min_players' => intval($post['event_min_players']),
					'event_max_players' => intval($post['event_max_players']),
					'event_price' => $post['event_price']
				];
				if ($this->eventModel->addUpdateCategory($cat_id, $update)) {
					$this->session->setFlashdata('success', "Category has been updated successfully.");
					return redirect()->to(base_url() . 'admin/event/categories');
				}
				$this->session->setFlashdata('error', 'Error occur! Please try again.');
				return redirect()->to(base_url() . 'admin/event/categories');
			}
		}
		$data['category'] = $category;
		$data['pagePath'] = 'Admin/Event/edit_category';
		return view('Admin/Layouts/admin', $data);
	}

	private function uploadImage($files, $h = 118, $w = 148)
	{
		$validationRule = [
			'page_image' => [
				'label' => 'Image File',
				'rules' => 'uploaded[page_image]|is_image[page_image]|mime_in[page_image,image/jpg,image/jpeg,image/gif,image/png]|max_size[page_image,4096]',
			],
		];
		if (!$this->validate($validationRule)) {
			return false;
		}
		$file = $this->request->getFile('page_image');
		$newName = $file->getRandomName();
		$file->move('./uploads/mobile/original', $newName);
		$image_name = $newName;

		$image = \Config\Services::image()
			->withFile('./uploads/mobile/original/' . $image_name)
			->resize($w, $h, true, 'height')
			->save('./uploads/mobile/thumb/' . $image_name);

		return $image_name;
	}
}

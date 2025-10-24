<?php

namespace App\Controllers\Admin;

use App\Controllers\BaseController;
use App\Models\Admin\UserModel;

class User extends BaseController
{
	protected $userModel;
	public function __construct()
	{
		helper('url');
		$this->userModel = new UserModel();
		$session = \Config\Services::session();
		$logged_in = $session->get('logged_in');
		if (!$session->has('admin_id') || $logged_in == false) {
			return redirect()->to(base_url() . 'admin/auth/login');
		}
	}

	public function users()
	{
		$data['users'] = $this->userModel->findAll();
		$data['pagePath'] = 'Admin/User/users';
		$data['pageJSPath'] = 'Admin/Elements/js/datatable';
		echo view('Admin/Layouts/admin', $data);
	}
}

<?php

namespace App\Controllers\Admin;

use App\Controllers\BaseController;
use App\Models\Admin\ProfileModel;
use App\Models\Admin\AuthModel;

class Profile extends BaseController {
	
	protected $profileModel;
	protected $authModel;
	protected $session;

	public function __construct() {
		$this->profileModel = new ProfileModel();
		$this->authModel = new AuthModel();
		$this->session = \Config\Services::session();
		$logged_in = $this->session->get('logged_in');
		if(!$this->session->has('admin_id') || $logged_in == false) {
			return redirect()->to(base_url().'admin/auth/login');
		}
	}
	
	public function dashboard(){
		$data['stats'] = $this->profileModel->findStats();
		$data['pagePath'] = 'Admin/Profile/dashboard';
		return view('Admin/Layouts/admin', $data);
	}

	public function logout() {
		//delete saved cookie info in table
		if(isset($_COOKIE['RMPASS'])) {
			$cookieData = $this->authModel->findCookeUser($_COOKIE['RMPASS']);
			if(!empty($cookieData)) {
				$this->authModel->deleteCookeData($cookieData->rmpassword_id);
			}
		}
		//unset session variable
		$this->session->remove(['admin_id', 'admin_name', 'admin_email', 'admin_image', 'logged_in']);
		$this->session->setFlashdata('success',"Logout successfully.");
		return redirect()->to(base_url().'admin/auth/login');
	}
	
	public function edit_profile() {
		$admin_id = $this->session->get('admin_id');
		if($this->request->getPost()){
			$validation = \Config\Services::validation();
			$validation->setRules([
				'admin_mobile' => 'trim|required|numeric|min_length[10]',
				'admin_name' => 'trim|required',
				'admin_email' => 'trim|required|valid_email'
			]);
			/*$validation->setErrorDelimiters(
				'<div class="alert alert-danger alert-dismissable">
					<i class="fa fa-ban"></i>
					<button aria-hidden="true" data-dismiss="alert" class="close" type="button">&#10006</button>
					<b>Error!</b>', '</div>'
			);*/
			if($validation->withRequest($this->request)->run()){
				$post = $this->request->getPost();
				if(!empty($_FILES['admin_image']['name']) && $_FILES['admin_image']['error'] == 0){  
					$image_name = $this->uploadImage($_FILES);
					if(empty($image_name)) {
						$this->session->setFlashdata('error','Error in image uploading! Please try again.');
						return redirect()->to(base_url().'admin/profile/edit_profile');
					}
					$old_image = $this->session->get('admin_image');
					unlink('./uploads/admin/original/'.$old_image);
					unlink('./uploads/admin/thumb/'.$old_image);
				}
				$old_email = $this->session->get('admin_email');
				$update = [
					'admin_name'  => $post['admin_name'],
					'admin_email' => $post['admin_email'],
					'admin_mobile' => $post['admin_mobile'],
					'admin_image' => ((!empty($image_name))?$image_name:$this->session->get('admin_image')),
				];
				if($this->profileModel->updateAdmin($admin_id, $update)){
					sendEmail($old_email, 'profile_update', ["{username}" => $post['admin_name']]);
					$this->session->set($update);
					$this->session->setFlashdata('success',"Profile has been updated successfully.");
					return redirect()->to(base_url().'admin/profile/dashboard');
				}
				$this->session->setFlashdata('error','Error occur! Please try again.');
				return redirect()->to(base_url().'admin/profile/edit_profile');
			}
		}
		$data['adminData'] = $this->profileModel->findAdminById($admin_id);
		$data['pagePath'] = 'Admin/Profile/edit_profile';
		return view('Admin/Layouts/admin', $data);
	}
	
	private function uploadImage($files) {
		$config['upload_path'] = './uploads/admin/original';
		$config['allowed_types'] = '*';
		$config['remove_spaces'] = true;
		$config['file_name'] = time() . '-' . preg_replace('/[^A-Za-z0-9\-.]/', '',$files['admin_image']['name']);
		$image_name = $config['file_name'];
		$upload = \Config\Services::upload($config);
		if(!$upload->do_upload('admin_image')) {
			return false;
		} else {
			$path = $upload->data();
			$configResize['image_library'] = 'gd2';
			$configResize['source_image'] = $path['full_path'];
			$configResize['new_image'] = './uploads/admin/thumb';
			$configResize['maintain_ratio'] = false;
			$configResize['width'] = 255;
			$configResize['height'] = 255;
			$imageLib = \Config\Services::image_lib($configResize);
			if(!$imageLib->resize()){
				return false;
			} else {
				return $image_name;
			}
		}
	}
	
	public function change_password() {
		$admin_id = $this->session->get('admin_id');
		if($this->request->getPost()){
			$validation = \Config\Services::validation();
			$validation->setRules([
				'upassword' => 'trim|required',
				'new_password' => 'trim|required',
				'confirm_password' => 'trim|required|matches[new_password]'
			]);
			/*$validation->setErrorDelimiters(
				'<div class="alert alert-danger alert-dismissable">
					<i class="fa fa-ban"></i>
					<button aria-hidden="true" data-dismiss="alert" class="close" type="button">&#10006</button>
					<b>Error!</b>', '</div>'
			);*/
			if($validation->withRequest($this->request)->run()){
				$post = $this->request->getPost();
				$adminData = $this->profileModel->findAdminById($admin_id);
				if($adminData->admin_password != md5($post['upassword'])){
					$this->session->setFlashdata('error','You entered incorrect current password.');
					return redirect()->to(base_url().'admin/profile/change_password');
				}
				$update = [
					'admin_password'  => md5($post['new_password'])
				];
				if($this->profileModel->updateAdmin($admin_id, $update)){
					sendEmail($adminData->admin_email, 'change_password', ["{username}" => $adminData->admin_name]);
					$this->session->setFlashdata('success',"Password has been updated successfully.");
					return redirect()->to(base_url().'admin/profile/dashboard');
				}
				$this->session->setFlashdata('error','Error occur! Please try again.');
				return redirect()->to(base_url().'admin/profile/change_password');
			}
		}
		$data['pagePath'] = 'Admin/Profile/change_password';
		return view('Admin/Layouts/admin', $data);
	}
}

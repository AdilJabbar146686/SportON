<?php

namespace App\Controllers\Admin;

use App\Controllers\BaseController;
use App\Models\Admin\AuthModel;
use App\Models\Admin\ProfileModel;

class Auth extends BaseController
{

	protected $authModel;
	protected $profileModel;
	protected $session;

	public function __construct()
	{
		$this->authModel = new AuthModel();
		$this->profileModel = new ProfileModel();
		$this->session = session();
		$logged_in = $this->session->get('logged_in');
		if ($this->session->has('admin_id') || $logged_in == true) {
			return redirect()->to(base_url() . 'admin/profile/dashboard');
		}
	}

	public function login()
	{
		$this->checkRemeberMe();
		if ($this->request->getPost()) {
			$validation = \Config\Services::validation();
			$validation->setRules([
				'uemail' => 'trim|required|valid_email',
				'upassword' => 'trim|required'
			]);
			/*$validation->setErrorDelimiters(
				'<div class="alert alert-danger alert-dismissable">
					<i class="fa fa-ban"></i>
					<button aria-hidden="true" data-dismiss="alert" class="close" type="button">&#10006</button>
					<b>Error!</b>', '</div>'
			);*/
			if ($validation->withRequest($this->request)->run()) {
				$post = $this->request->getPost();
				$adminData  = $this->authModel->isValidLogin($post['uemail'], $post['upassword']);
				if (!empty($adminData) && $adminData->admin_password === md5($post['upassword'])) {
					if (isset($post['remember_me']) && $post['remember_me'] == 'on') {
						$this->saveRemeberMe($adminData->admin_id, 1);
					}
					$this->createSession($adminData);
					return \redirect()->to(base_url() . 'admin/profile/dashboard');
				} else {
					$this->session->setFlashdata('error', "Invalid username or password. Please try again.");
				}
			}
		}
		$data['pagePath'] = 'Admin/Auth/login';
		return view('Admin/Auth/login', $data);
	}

	private function createSession($row)
	{
		if (empty($row)) {
			return false;
		}
		$admin = [
			'admin_id' => $row->admin_id,
			'admin_name' => $row->admin_name,
			'admin_email' => $row->admin_email,
			'admin_image' => (!empty($row->admin_image) ? $row->admin_image : 'nopic.jpg'),
			'logged_in' => TRUE
		];
		$this->session->set($admin);
		return true;
	}

	private function checkRemeberMe()
	{
		if (isset($_COOKIE['RMPASS'])) {
			$cookieData = $this->authModel->findCookeUser($_COOKIE['RMPASS']);
			if (!empty($cookieData)) {
				$userData = $this->profileModel->findAdminById($cookieData->rmpassword_user_id);
				if (!empty($userData)) {
					$this->createSession($userData);
					return redirect()->to(base_url() . 'admin/profile/dashboard');
				}
			}
		}
	}

	private function saveRemeberMe($user_id, $user_type)
	{
		$user_id = intval($user_id);
		$user_type = intval($user_type);
		if ($user_id < 0 || $user_type < 0) {
			return;
		}
		$token = $this->authModel->getUniqueToken();
		setcookie('RMPASS', $token, time() + (86400 * 30 * 7), "/"); // 7 days
		$expire = date('Y-m-d h:i:s', strtotime('+7 days'));
		$ip = $_SERVER['REMOTE_ADDR'] ?? '';
		$browser = strtolower($_SERVER['HTTP_USER_AGENT'] ?? '');
		$rmdata = [
			'rmpassword_user_id' => $user_id,
			'rmpassword_user_type' => $user_type,
			'rmpassword_token' => md5($token),
			'rmpassword_browser' => $browser,
			'rmpassword_ip' => $ip,
			'rmpassword_expire' => $expire
		];
		$this->authModel->saveRemeberMe($rmdata);
		return true;
	}

	public function forgotPassword()
	{
		if ($this->request->getPost()) {
			$validation = \Config\Services::validation();
			$validation->setRules([
				'uemail' => 'trim|required|valid_email'
			]);
			/*$validation->setErrorDelimiters(
				'<div class="alert alert-danger alert-dismissable">
					<i class="fa fa-ban"></i>
					<button aria-hidden="true" data-dismiss="alert" class="close" type="button">&#10006</button>
					<b>Error!</b>', '</div>'
			);*/
			if ($validation->withRequest($this->request)->run()) {
				$post = $this->request->getPost();
				$adminData = $this->authModel->getAdminByEmail($post['uemail']);
				if (!empty($adminData) && $adminData->admin_email === $post['uemail']) {
					if ($adminData->admin_token_expire > date('Y-m-d H:i:s')) {
						$this->session->setFlashdata('error', 'Your request to reset password has already been placed within last 30 minutes. Please check your email or retry after 30 minutes of your previous request.');
						return redirect()->to(base_url() . 'admin/auth/login');
					}
					$token = getRandomPassword(25);
					$forgotdata = [
						'admin_token' => md5($token),
						'admin_token_expire' => date('Y-m-d H:i:s', strtotime("+30 minutes"))
					];
					if ($this->profileModel->updateAdmin($adminData->admin_id, $forgotdata)) {
						$reset_url = base_url() . "admin/auth/resetPassword/" . $token;
						sendEmail($adminData->admin_email, 'forgot_password', ["{reset_url}" => $reset_url, "{username}" => $adminData->admin_name]);
						$this->session->setFlashdata('success', 'Your password instructions has been sent to your email. Please check your email.');
						return redirect()->to(base_url() . 'admin/auth/login');
					}
					$this->session->setFlashdata('error', 'Error occur! Please try again.');
					return redirect()->to(base_url() . 'admin/auth/login');
				}
				$this->session->setFlashdata('error', 'This email address does not exist in our database.');
				return redirect()->to(base_url() . 'admin/auth/login');
			}
		}
		$data['pagePath'] = 'Admin/Auth/forgotPassword';
		echo view('Admin/Layouts/login', $data);
	}

	public function resetPassword($activation_key)
	{
		$adminData = $this->authModel->getAdminByToken($activation_key);
		if ($this->request->getPost() && !empty($adminData)) {
			$validation = \Config\Services::validation();
			$validation->setRules([
				'upassword' => 'trim|required',
				'confpassword' => 'trim|required|matches[upassword]'
			]);
			/*$validation->setErrorDelimiters(
				'<div class="alert alert-danger alert-dismissable">
					<i class="fa fa-ban"></i>
					<button aria-hidden="true" data-dismiss="alert" class="close" type="button">&#10006</button>
					<b>Error!</b>', '</div>'
			);*/
			if ($validation->withRequest($this->request)->run()) {
				$post = $this->request->getPost();
				$token = getRandomPassword(25);
				$passworddata = [
					'admin_password' => md5($post['upassword']),
					'admin_token' => md5($token),
					'admin_token_expire' => date('Y-m-d H:i:s')
				];
				if ($this->profileModel->updateAdmin($adminData->admin_id, $passworddata)) {
					sendEmail($adminData->admin_email, 'reset_password', ["{username}" => $adminData->admin_name]);
					$this->session->setFlashdata('success', "Password changed successfully. Please login here.");
					return redirect()->to(base_url() . 'admin/auth/login');
				}
				$this->session->setFlashdata('error', 'Error occur! Please try again.');
				return redirect()->to(base_url() . 'admin/auth/login');
			}
			$this->session->setFlashdata('formError', $validation->listErrors());
			return redirect()->to(base_url() . 'admin/auth/resetPassword/' . $activation_key);
		} else if (!$this->request->getPost() && !empty($adminData)) {
			$data['pagePath'] = 'Admin/Auth/resetPassword';
			$data['activation_key'] = $activation_key;
			echo view('Admin/Layouts/login', $data);
		} else {
			$this->session->setFlashdata('error', "Expired link! Please try with valid link.");
			return redirect()->to(base_url() . 'admin/auth/login');
		}
	}
}

<?php

namespace App\Controllers\Admin;

use App\Controllers\BaseController;
use App\Models\Admin\ManagerModel;

class Manager extends BaseController
{

	protected $managerModel;
	protected $session;

	public function __construct()
	{
		$this->managerModel = new ManagerModel();
		$this->session = \Config\Services::session();
		helper(['url', 'form']);
		$logged_in = $this->session->get('logged_in');
		if (!$this->session->has('admin_id') || $logged_in == false) {
			return redirect()->to(base_url() . 'admin/auth/login');
		}
	}

	public function edit_settings()
	{
		$admin_id = $this->session->get('admin_id');
		if ($this->request->getMethod() == 'post') {
			$validation = \Config\Services::validation();
			$validation->setRules([
				'conf_website_mode' => 'required',
				'conf_website_name' => 'required',
				'conf_emails_from' => 'required|valid_email',
				'conf_notification_email' => 'required|valid_email',
				'conf_smtp_host' => 'required',
				'conf_smtp_port' => 'required',
				'conf_smtp_username' => 'required',
				'conf_smtp_password' => 'required',
				'conf_page_size' => 'required'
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
				if ($this->request->getFile('conf_website_logo')->isValid()) {
					$image_name = $this->uploadImage($this->request->getFile('conf_website_logo'));
					if (empty($image_name)) {
						$this->session->setFlashdata('error', 'Error in image uploading! Please try again.');
						return redirect()->to(base_url() . 'admin/manager/edit_settings');
					}
				}
				$update = [
					'conf_website_name' => $post['conf_website_name'],
					'conf_emails_from' => $post['conf_emails_from'],
					'conf_notification_email'  => $post['conf_notification_email'],
					'conf_smtp_email' => $post['conf_smtp_email'],
					'conf_smtp_host' => $post['conf_smtp_host'],
					'conf_smtp_port' => $post['conf_smtp_port'],
					'conf_smtp_username' => $post['conf_smtp_username'],
					'conf_smtp_password' => $post['conf_smtp_password'],
					'conf_website_logo' => (!empty($image_name) ? $image_name : CONF_WEBSITE_LOGO),
					'conf_website_mode'  => $post['conf_website_mode'],
					'conf_page_size' => $post['conf_page_size']
				];
				if ($this->managerModel->updateConfig($update)) {
					$this->session->setFlashdata('success', "Settings has been updated successfully.");
					return redirect()->to(base_url() . 'admin/manager/edit_settings');
				}
				$this->session->setFlashdata('error', 'Error occur! Please try again.');
				return redirect()->to(base_url() . 'admin/manager/edit_settings');
			}
		}
		$data['pagePath'] = 'Admin/Manager/edit_settings';
		return view('Admin/Layouts/admin', $data);
	}

	private function uploadImage($file)
	{
		$fileName = time() . '-' . preg_replace('/[^A-Za-z0-9\-.]/', '', $file->getName());
		$file->move('./assets/website/original', $fileName);
		$image = \Config\Services::image()
			->withFile('./assets/website/original/' . $fileName)
			->resize(120, 90, true, 'height')
			->save('./assets/website/thumb/' . $fileName);
		return $fileName;
	}

	public function email_templates()
	{
		$data['templates'] = $this->managerModel->findAllEmailTemplates();
		$data['pagePath'] = 'Admin/Manager/email_templates';
		$data['pageJSPath'] = 'Admin/Elements/js/datatable';
		return view('Admin/Layouts/admin', $data);
	}

	public function edit_email_template($template_id)
	{
		if (strlen($template_id) < 10) {
			$this->session->setFlashdata('error', 'Invalid Link! Please try again.');
			return redirect()->to(base_url() . 'admin/manager/email_templates');
		}
		$template_id = convert_uudecode(base64_decode($template_id));
		$template = $this->managerModel->getEmailTemplateById($template_id);
		if (!isset($template->etpl_id)) {
			$this->session->setFlashdata('error', 'Invalid Link! Please try again.');
			return redirect()->to(base_url() . 'admin/manager/email_templates');
		}
		if ($this->request->getMethod() == 'post') {
			$validation = \Config\Services::validation();
			$validation->setRules([
				'etpl_subject' => 'required',
				'etpl_body' => 'required'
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
					'etpl_subject' => $post['etpl_subject'],
					'etpl_body' => $post['etpl_body'],
					'etpl_status' => $post['etpl_status']
				];
				if ($this->managerModel->updateEmailTemplate($template_id, $update)) {
					$this->session->setFlashdata('success', "Email Template has been updated successfully.");
					return redirect()->to(base_url() . 'admin/manager/email_templates');
				}
				$this->session->setFlashdata('error', 'Error occur! Please try again.');
				return redirect()->to(base_url() . 'admin/manager/edit_email_template');
			}
		}
		$data['template'] = $template;
		$data['pagePath'] = 'Admin/Manager/edit_email_template';
		return view('Admin/Layouts/admin', $data);
	}

	public function edit_mobile_pages()
	{
		if ($this->request->getMethod() == 'post') {
			$validation = \Config\Services::validation();
			$validation->setRules([
				'privacy_policy' => 'required',
				'terms_condition' => 'required'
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
				$this->managerModel->updateMobilePage('privacy_policy', $post['privacy_policy']);
				$this->managerModel->updateMobilePage('terms_condition', $post['terms_condition']);
				$this->session->setFlashdata('success', "Pages has been updated successfully.");
				return redirect()->to(base_url() . 'admin/manager/edit_mobile_pages');
			}
		}
		$data['terms_condition'] = $this->managerModel->findMobilePage('terms_condition');
		$data['privacy_policy'] = $this->managerModel->findMobilePage('privacy_policy');
		$data['pagePath'] = 'Admin/Manager/edit_mobile_pages';
		return view('Admin/Layouts/admin', $data);
	}
}

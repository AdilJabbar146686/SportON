<?php

use CodeIgniter\Email\Email;
use CodeIgniter\Database\Database;

	if (!function_exists('sendEmail')) {
		function sendEmail($to, $template_slug, $replace_vars = array())
		{
			try {
				$db = db_connect();
				$template = $db->table('tbl_email_templates')->where(['etpl_slug' => $template_slug])->get()->getRow();
			} catch (Exception $e) {
				// If email templates table doesn't exist, just log and return false
				log_message('error', 'Email template table not found: ' . $e->getMessage());
				return false;
			}
	
		if (empty($template) || empty($template->etpl_subject) || empty($template->etpl_body) || $template->etpl_status != 1) {
			$template_title = $template->etpl_subject ?? 'Unknown';
			$template = $db->table('tbl_email_templates')->where(['etpl_slug' => 'default_notification'])->get()->getRow();
			$subject = $template->etpl_subject;
			$body = $template->etpl_body;
			$adminData = $db->table('tbl_admin')->where(['admin_id' => 1])->get()->getRow();
			$replace_vars = array_merge($replace_vars, [
				'{username}' => $adminData->admin_name,
				'{message}' => "There is a problem with the email template having subject ($template_title). Please review it in the admin panel.",
			]);
			$to = CONF_NOTIFICATION_EMAIL;
		} else {
			$subject = $template->etpl_subject;
			$body = $template->etpl_body;
		}

		$replace_vars = array_merge($replace_vars, [
			'{url}' => base_url(),
			'{sitename}' => CONF_WEBSITE_NAME,
		]);

		foreach ($replace_vars as $key => $val) {
			$body = str_replace($key, $val, $body);
		}

		if (CONF_SMTP_EMAIL == 1) {
			$email = \Config\Services::email();
			$config = [
				'protocol' => "smtp",
				'SMTPHost' => CONF_SMTP_HOST,
				'SMTPPort' => CONF_SMTP_PORT,
				'SMTPUser' => CONF_SMTP_USERNAME,
				'SMTPPass' => CONF_SMTP_PASSWORD,
				'charset' => "utf-8",
				'mailType' => "html",
				'newline' => "\r\n"
			];
			$email->initialize($config);
			$email->setFrom(CONF_EMAILS_FROM, CONF_WEBSITE_NAME);
			$email->setTo($to);
			$email->setSubject($subject);
			$email->setMessage($body);
			$email->send();
		} else {
			$headers  = 'MIME-Version: 1.0' . "\r\n";
			$headers .= 'Content-type: text/html; charset=iso-8859-1' . "\r\n";
			$headers .= 'From: ' . CONF_EMAILS_FROM . "\r\n";
			mail($to, $subject, $body, $headers);
		}
		return true;
	}
}

if (!function_exists('getRandomPassword')) {
	function getRandomPassword($n)
	{
		$chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890';
		$pass = '';
		for ($i = 0; $i < $n; $i++) {
			$pass .= $chars[rand(0, strlen($chars) - 1)];
		}
		return $pass;
	}
}

if (!function_exists('createUniqueSlug')) {
	function createUniqueSlug($string)
	{
		$slug = preg_replace('/[^A-Za-z0-9-]+/', '-', $string);
		$db = db_connect();
		$query = $db->table('tbl_pages')->where(['tbl_slug' => $slug])->get();
		if ($query->getNumRows() > 0) {
			return createUniqueSlug($string . '-' . $query->getNumRows());
		}
		return $slug;
	}
}

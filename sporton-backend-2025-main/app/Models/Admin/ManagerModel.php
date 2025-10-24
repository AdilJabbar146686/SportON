<?php

namespace App\Models\Admin;

use CodeIgniter\Model;

class ManagerModel extends Model {

	protected $table = 'tbl_configurations';
	protected $primaryKey = 'conf_id';
	protected $returnType = 'object';
	protected $useTimestamps = false;

	public function updateConfig($values) {
		if(empty($values)){
			return false;
		}
		foreach($values as $key => $val) {
			$this->db->table($this->table)->update(['conf_value' => $val], ['conf_name' => $key]);
		}
		return true;
	}
	
	public function findAllEmailTemplates() {
		return $this->db->table('tbl_email_templates')->get()->getResult();
	}
	
	public function updateEmailTemplate($template_id, $update) {
		$template_id = intval($template_id);
		if($template_id < 0 || empty($update)){
			return false;
		}
		return $this->db->table('tbl_email_templates')->update($update, ['etpl_id' => $template_id]);
	}
	
	public function getEmailTemplateById($template_id) {
		$template_id = intval($template_id);
		if($template_id < 0){
			return false;
		}
		return $this->db->table('tbl_email_templates')->where('etpl_id', $template_id)->get()->getFirstRow();
	}
	
	public function findMobilePage($page_slug) {
		$result = $this->db->table('tbl_mobile_pages')->where('page_slug', $page_slug)->get()->getFirstRow();
		return $result ? $result->page_description : false;
	}
	
	public function updateMobilePage($page_slug, $description) {
		$this->db->table('tbl_mobile_pages')->update(['page_description' => $description], ['page_slug' => $page_slug]);
	}
}


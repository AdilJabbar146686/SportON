<?php

namespace App\Models\Admin;

use CodeIgniter\Model;

class ProfileModel extends Model {

	protected $table = 'tbl_admin';
	protected $primaryKey = 'admin_id';
	protected $returnType = 'object';
	protected $useTimestamps = false;

	public function findAdminById($admin_id) {
		$admin_id = intval($admin_id);
		if($admin_id < 0){
			return false;
		}
		return $this->where('admin_id', $admin_id)->first();
	}
	
	public function updateAdmin($admin_id, $update) {
		$admin_id = intval($admin_id);
		if($admin_id < 0 || empty($update)){
			return false;
		}
		return $this->update($admin_id, $update);
	}
	
	public function findStats() {
		$db = \Config\Database::connect();
		$query = $db->query("SELECT COUNT(user_id) as total_users FROM tbl_users");
		$users = $query->getRow();
		$data['totalUsers'] = $users->total_users;
		
		$query = $db->query("SELECT COUNT(event_id) as total_events FROM tbl_events");
		$events = $query->getRow();
		$data['totalEvents'] = $events->total_events;
		return $data;
	}
}

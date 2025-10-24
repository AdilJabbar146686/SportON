<?php

namespace App\Models\Admin;

use CodeIgniter\Model;

class EventModel extends Model {

	protected $table = 'tbl_events';
	protected $primaryKey = 'event_id';
	protected $returnType = 'object';
	protected $useTimestamps = false;

	public function findAllCategories() {
		return $this->db->table('tbl_sports_category')->orderBy('category_name', 'asc')->get()->getResult();
	}
	
	public function addUpdateCategory($cat_id, $update) {
		$cat_id = intval($cat_id);
		if(empty($update)){
			return false;
		}
		if($cat_id != 0) {
			return $this->db->table('tbl_sports_category')->update($update, ['category_id' => $cat_id]);
		} else {
			return $this->db->table('tbl_sports_category')->insert($update);
		}
	}
	
	public function getCategoryById($cat_id) {
		$cat_id = intval($cat_id);
		if($cat_id < 0){
			return false;
		}
		return $this->db->table('tbl_sports_category')->where('category_id', $cat_id)->get()->getFirstRow();
	}
	
	public function findAllEvents() {
		return $this->db->table($this->table)
			->select('event_id, event_title, event_location, event_status, IF(user_name != "", user_name, user_email) as user_name, category_name, DATE_FORMAT(event_start_date, "%d %b %h:%i %p") as start_date, DATE_FORMAT(event_end_date, "%d %b %h:%i %p") as end_date')
			->join('tbl_sports_category', 'event_sports_category_id = category_id', 'left')
			->join('tbl_users', 'event_user_id = user_id', 'left')
			->orderBy('event_date_added', 'desc')
			->get()
			->getResult();
	}
	
	public function addUpdateEvent($event_id, $update) {
		$event_id = intval($event_id);
		if(empty($update)){
			return false;
		}
		if($event_id != 0) {
			return $this->db->table($this->table)->update($update, ['event_id' => $event_id]);
		} else {
			return $this->db->table($this->table)->insert($update);
		}
	}
	
	public function getEventById($event_id) {
		$event_id = intval($event_id);
		if($event_id < 0){
			return false;
		}
		return $this->db->table($this->table)->where('event_id', $event_id)->get()->getResultArray();
	}
	
	public function getDropDwonCategory($active = 0) {
		$query = $this->db->table('tbl_sports_category')->select('category_id, category_name')->orderBy('category_name', 'asc');
		if($active == 1) {
			$query->where('category_status', 1);
		}
		return $query->get()->getResult();
	}
	
	public function deleteEvent($event_id) {
		$event_id = intval($event_id);
		if($event_id < 0){
			return false;
		}
		return $this->db->table($this->table)->delete(['event_id' => $event_id]);
	}
}


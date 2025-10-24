<?php

namespace App\Models;

use CodeIgniter\Model;

class MobileModel extends Model
{
	protected $db;
	public function __construct()
	{
		$this->db = \Config\Database::connect();
	}

	public function isValidLogin($uemail, $upassword)
	{
		$password = md5($upassword);
		$builder = $this->db->table('tbl_users');
		$builder->where("user_email = '$uemail'");
		$query = $builder->get();

		if ($query->getNumRows() > 0) {
			return $query->getFirstRow();
		}
		return false;
	}

	public function isSamePassword($uid, $upassword)
	{
		$condition = array(
			'user_id' => $uid,
			'user_password' => md5($upassword)
		);
		$builder = $this->db->table('tbl_users'); // Use correct table name
		$builder->where($condition);
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return true;
		}
		return false;
	}

	public function saveDevice($row)
	{
		$builder = $this->db->table('tbl_devices');
		//remove all token for previous date
		$builder->delete(array('device_token' => $row['device_token']));
		$builder->insert($row);
		return true;
	}

	public function deleteDevice($token)
	{
		$builder = $this->db->table('tbl_devices');
		//remove all token for previous date
		$builder->delete(array('device_token' => $token));
		return true;
	}

	public function removeFriend($user_id, $friend_id)
	{
		$builder = $this->db->table('tbl_friends');
		$builder->where("(friend_from_request = $user_id AND friend_to_request = $friend_id)");
		$builder->orWhere("(friend_from_request = $friend_id AND friend_to_request = $user_id)");
		//$this->db->delete('tbl_friends', array('friend_from_request' =>$user_id,'friend_to_request'=>$friend_id));
		//$this->db->delete('tbl_friends', array('friend_from_request' =>$friend_id,'friend_to_request'=>$user_id));
		$builder->delete();
		return true;
	}

	public function getUserById($user_id)
	{
		$user_id = intval($user_id);
		if (intval($user_id) < 0) {
			return false;
		}
		$builder = $this->db->table('tbl_users');
		$builder->where(array('user_id' => $user_id));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return $query->getFirstRow();
		}
		return false;
	}

	public function getUserByEmail($email)
	{
		$builder = $this->db->table('tbl_users');
		$builder->where(array('user_email' => $email));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return $query->getFirstRow();
		}
		return false;
	}

	public function getUserByEmailForFacebook($email)
	{
		$builder = $this->db->table('tbl_users');
		$builder->where(array('user_email' => $email, 'user_social_login' => 1));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return $query->getFirstRow();
		}
		return false;
	}

	public function getUserByEmailAndToken($email, $token)
	{
		$builder = $this->db->table('tbl_users');
		$builder->where(array('user_email' => $email, 'user_token' => $token));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return $query->getFirstRow();
		}
		return false;
	}

	public function getUserActiveStatus($user_id)
	{
		$user_id = intval($user_id);
		if (intval($user_id) < 0) {
			return false;
		}
		$builder = $this->db->table('tbl_users');
		$builder->select('user_active_status');
		$builder->where(array('user_id' => $user_id));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return $query->getFirstRow();
		}
		return false;
	}

	public function isUniqueEditEmail($user_id, $email)
	{
		$user_id = intval($user_id);
		if (intval($user_id) < 0 || empty($email)) {
			return false;
		}
		$builder = $this->db->table('tbl_users');
		$builder->where(array('user_id !=' => $user_id, 'user_email' => $email));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return false;
		}
		return true;
	}

	public function isUniqueRegisterEmail($email)
	{
		if (empty($email)) {
			return false;
		}
		$builder = $this->db->table('tbl_users'); // Use correct table name
		$builder->where(array('user_email' => $email));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return false;
		}
		return true;
	}

	public function isUniqueRegisterEmailForSocial($email)
	{
		if (empty($email)) {
			return false;
		}
		$builder = $this->db->table('tbl_users'); // Use correct table name
		$builder->where(array('user_email' => $email, 'user_social_login' => 1));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return false;
		}
		return true;
	}

	public function isUniqueUsername($username)
	{
		if (empty($username)) {
			return false;
		}
		$builder = $this->db->table('tbl_users'); // Use correct table name
		$builder->where(array('user_login_name' => $username));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return false;
		}
		return true;
	}
	public function registerUser($insert)
	{
		if (empty($insert)) {
			return false;
		}
		// Add required fields for tbl_users table
		$insert['user_added'] = date('Y-m-d H:i:s');
		$insert['user_location'] = $insert['user_location'] ?? '';
		$insert['user_notification'] = 1;
		$insert['user_token'] = '';
		$insert['user_social_login'] = 0;
		$insert['user_status'] = 1;
		
		$builder = $this->db->table('tbl_users'); // Use correct table name
		if ($builder->insert($insert)) {
			return $this->db->insertID();
		}
		return false;
	}

	public function updateUser($user_id, $update)
	{
		$user_id = intval($user_id);
		if (intval($user_id) < 0 || empty($update)) {
			return false;
		}
		$builder = $this->db->table('tbl_users'); // Use correct table name
		$builder->where('user_id', $user_id);
		if ($builder->update($update)) {
			return true;
		}
		return false;
	}

	public function getAllCategories($active = 0)
	{
		$active = intval($active);
		$builder = $this->db->table('tbl_sports_category');
		$builder->select('category_id,category_name,category_icon');
		$builder->orderBy("category_id", "asc");
		if ($active == 1) {
			$builder->where(array('category_status' => 1));
		} else {
		}
		$query = $builder->get();
		return $query->getResultArray();
	}

	public function getSportsCategories($user_sports)
	{
		$builder = $this->db->table('tbl_sports_category');
		$builder->select('category_id,category_name,category_icon');
		$builder->orderBy("category_name", "asc");
		if (!empty($user_sports)) {
			$categories = json_decode($user_sports);
			$builder->whereIn('category_id', $categories);
			$builder->where(array('category_status' => 1));
		} else {
			$builder->where(array('category_status' => 1));
		}
		$query = $builder->get();
		return $query->getResultArray();
	}

	public function addEvent($event)
	{
		if (empty($event)) {
			return false;
		}
		$builder = $this->db->table('tbl_events');
		if ($builder->insert($event)) {
			return $this->db->insertID();
		}
		return false;
	}

	// 2016-01-23, Upwork add new public function to update event.
	public function updateEvent($event_id, $update)
	{
		$event_id = intval($event_id);
		if (intval($event_id) < 0 || empty($update)) {
			return false;
		}
		$builder = $this->db->table('tbl_events');
		$builder->where('event_id', $event_id);
		if ($builder->update($update)) {
			return true;
		}
		return false;
	}

	public function getEventById($event_id)
	{
		$event_id = intval($event_id);
		if ($event_id < 0) {
			return false;
		}
		$builder = $this->db->table('tbl_events');
		$builder->select(
			array(
				'event_id',
				'event_user_id',
				'event_sports_category_id',
				'event_title',
				'event_description',
				"event_image",
				'event_location',
				'category_name',
				'category_icon',
				"event_start_date as event_start_date_original",
				"event_end_date as event_end_date_original",
				"event_rating_date as event_rating_date_original",
				"DATE_FORMAT(event_start_date,'%W, %M, %D, %l:%i %p-') as event_start_date",
				"DATE_FORMAT(event_end_date,'%l:%i %p') as event_end_date",
				'user_name',
				"IF(user_image != '',user_image,'default_pic.jpeg') as user_image",
				'event_privacy',
				'event_gender',
				'event_minimum_skills',
				'event_players',
				'event_price',
				'event_latitude',
				'event_longitude',
				'event_user_id',
				'event_sports_category_id',
				'event_rating_date'
			)
		);
		$builder->join('tbl_sports_category', 'event_sports_category_id = category_id', 'left');
		$builder->join('tbl_users', 'event_user_id = user_id', 'left');
		$builder->where(array('event_id' => $event_id, 'event_status' => 1));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return $query->getFirstRow();
		}
		return false;
	}

	public function getAllEvents($user_id = 0, $event_type, $request_time)
	{
		$user_id = intval($user_id);
		$request_time_date = (!empty($request_time) ? $request_time : date('Y-m-d H:i:s'));
		$conditions = array('event_status' => 1);
		$builder = $this->db->table('tbl_events');
		if ($event_type == 2) {
			$conditions = array_merge($conditions, array('event_user_id' => $user_id, 'event_start_date >' => $request_time_date));
		} else if ($event_type == 3) {
			$conditions = array_merge($conditions, array('event_start_date >' => $request_time_date));
			$event_ids = $this->getUserSaveEventsId($user_id);
			if (empty($event_ids)) {
				return array();
			}
			$builder->whereIn('event_id', $event_ids);
		} else if ($event_type == 4) {
			$conditions = array_merge($conditions, array('event_start_date >' => $request_time_date));
			/*Only retrieve the attanding events by this event_type*/
			$event_ids = $this->getUserAttandingEventsId($user_id);
			if (empty($event_ids)) {
				return array();
			}
			$builder->whereIn('event_id', $event_ids);
		} else if ($event_type == 5) {
			// Query for archived events list.
			$conditions = array_merge($conditions, array('event_start_date <' => $request_time_date));
			/*Only retrieve the attanding events by this event_type*/
			$event_ids = $this->getUserOwnedAndAttendedEventsId($user_id);
			if (!empty($event_ids)) {
				$builder->whereIn('event_id', $event_ids);
			}
		} else {
			$conditions = array_merge($conditions, array('event_start_date >' => $request_time_date));
			$not_attanding_event_ids = $this->getUserNotAttandingEventsId($user_id);
			if (!empty($not_attanding_event_ids)) {
				$builder->whereNotIn('event_id', $not_attanding_event_ids);
			}
		}
		$builder->select(array('event_id', 'event_user_id', 'event_title', 'event_description', 'event_image', 'event_location', 'category_name', 'category_icon', "DATE_FORMAT(event_start_date,'%d <br><b> %b <\b>') as start_date", "DATE_FORMAT(event_start_date,'%h:%i %p') as start_time", "DATE_FORMAT(event_end_date,'%b %d') as end_date", "DATE_FORMAT(event_end_date,'%h:%i %p') as end_time", 'event_start_date', 'event_end_date', "event_latitude", "event_longitude", 'event_sports_category_id'));
		$builder->join('tbl_sports_category', 'event_sports_category_id = category_id', 'left');
		if ($event_type == 5) {
			$builder->orderBy('event_start_date', 'desc');
		} else {
			$builder->orderBy('event_start_date', 'asc');
		}
		$builder->where($conditions);
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return $query->getResultArray();
		}
		return array();
	}

	public function getUserOwnedAndAttendedEventsId($user_id)
	{
		$owned_and_attanding_event_ids = array();
		$user_id = intval($user_id);
		$builder = $this->db->table('tbl_events');
		if ($user_id < 0) {
			return false;
		}
		$event_ids = $this->getUserAttandingEventsId($user_id);
		if (!empty($event_ids)) {
			$builder->whereIn('event_id', $event_ids);
		}
		$builder->orWhere('event_user_id', $user_id);

		$builder->where(array('event_status' => 1));
		$query = $builder->get();
		$results = $query->getResultArray();
		foreach ($results as $result) {
			$owned_and_attanding_event_ids[] = $result['event_id'];
		}
		return array_unique($owned_and_attanding_event_ids);
	}

	public function getUserNotAttandingEventsId($user_id)
	{
		$not_attanding_event_ids = array();
		$user_id = intval($user_id);
		$builder = $this->db->table('tbl_event_to_users');
		if ($user_id < 0) {
			return false;
		}
		$builder->where(array('evnt_user_id' => $user_id, 'evnt_type' => 3));
		$query = $builder->get();
		$results = $query->getResultArray();
		foreach ($results as $result) {
			$not_attanding_event_ids[] = $result['evnt_event_id'];
		}
		return array_unique($not_attanding_event_ids);
	}

	/* Add this public function for get events only for attending items. */
	public function getUserAttandingEventsId($user_id)
	{
		$attanding_event_ids = array();
		$user_id = intval($user_id);
		$builder = $this->db->table('tbl_event_to_users');
		if ($user_id < 0) {
			return false;
		}
		$builder->where(array('evnt_user_id' => $user_id, 'evnt_type' => 1));
		$query = $builder->get();
		$results = $query->getResultArray();
		foreach ($results as $result) {
			$attanding_event_ids[] = $result['evnt_event_id'];
		}
		return array_unique($attanding_event_ids);
	}

	public function getUserSaveEventsId($user_id)
	{
		$event_ids = array();
		$user_id = intval($user_id);
		$builder = $this->db->table('tbl_save_events');
		if ($user_id < 0) {
			return false;
		}
		$builder->where(array('save_events_user_id' => $user_id));
		$query = $builder->get();
		$results = $query->getResultArray();
		foreach ($results as $result) {
			$event_ids[] = $result['save_events_event_id'];
		}
		return array_unique($event_ids);
	}

	public function getEventUserStatus($user_id, $event_id)
	{
		$builder = $this->db->table('tbl_event_to_users');
		$builder->where(array('evnt_event_id' => $event_id, 'evnt_user_id' => $user_id));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			$row = $query->getFirstRow();
			if ($row->evnt_type == 1) {
				return 'attending';
			} else if ($row->evnt_type == 2) {
				return 'maybe';
			} else {
				return 'notattending';
			}
		}
		return 'pending';
	}

	public function saveUserEvent($event)
	{
		$builder = $this->db->table('tbl_save_events');
		if (empty($event)) {
			return false;
		}
		if ($builder->insert($event)) {
			return true;
		}
		return false;
	}

	public function getPageBySlug($page_slug)
	{
		$builder = $this->db->table('tbl_mobile_pages');
		$builder->where(array('page_slug' => $page_slug));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return $query->getFirstRow();
		}
		return false;
	}

	public function getRandomUsers($user_id, $limit = 10)
	{
		$builder = $this->db->table('tbl_users');
		$limit = intval($limit);
		$users_friend_ids = $this->findUsersfriendIds($user_id);
		if (!empty($users_friend_ids)) {
			$ignore = array_merge($users_friend_ids, array($user_id));
		} else {
			$ignore = [$user_id];
		}
		$builder->select(array('user_id', "IF(user_name != '',user_name,user_email) as user_name", "IF(user_image != '',user_image,'default_pic.jpeg') as user_image"));
		$builder->whereNotIn('user_id', $ignore);
		$builder->limit($limit);
		$builder->orderBy('user_id', 'RANDOM');
		$builder->where(array('user_status' => 1));
		$query = $builder->get();
		return $query->getResultArray();
	}

	public function findUsersFriendIds($user_id, $request_status = 0)
	{
		$builder = $this->db->table('tbl_friends');
		$friend_ids = array();
		$user_id = intval($user_id);
		if ($user_id < 0) {
			return false;
		}
		$builder->where("(friend_from_request = $user_id OR friend_to_request = $user_id)");
		if (intval($request_status) != 0) {
			$builder->where(array('friend_request_status' => $request_status));
		}
		$query = $builder->get();
		$results = $query->getResultArray();
		foreach ($results as $result) {
			$friend_ids[] = $result['friend_from_request'];
			$friend_ids[] = $result['friend_to_request'];
		}
		return array_diff(array_unique($friend_ids), array($user_id));
	}

	public function getAllFriends($user_id = 0)
	{
		$builder = $this->db->table('tbl_users');
		$user_id = intval($user_id);
		if ($user_id < 0) {
			return array();
		}
		$users_friend_ids = $this->findUsersFriendIds($user_id, 1);
		if (empty($users_friend_ids)) {
			return array();
		}
		$builder->select(array('user_id', "IF(user_name != '',user_name,user_email) as user_name", "IF(user_image != '',user_image,'default_pic.jpeg') as user_image", 'user_sex'));
		$builder->whereIn('user_id', $users_friend_ids);
		$builder->orderBy('user_name', 'asc');
		$builder->where(array('user_status' => 1));
		$query = $builder->get();
		return $query->getResultArray();
	}

	public function findAllUserDevice($user_id = 0)
	{
		$device_ids = array();
		$builder = $this->db->table('tbl_devices');
		$builder->select('device_token');
		$builder->where(array('device_user_id' => $user_id));
		$query = $builder->get();
		$tokens =  $query->getResultArray();
		foreach ($tokens as $token) {
			$device_ids[] = $token['device_token'];
		}
		return $device_ids;
	}

	public function isAlreadyFriends($user_id, $friend_id)
	{
		$builder = $this->db->table('tbl_friends');
		$user_id = intval($user_id);
		$friend_id = intval($friend_id);
		if ($user_id <= 0 || $friend_id <= 0) {
			return false;
		}
		$builder->where("(friend_from_request = $user_id AND friend_to_request = $friend_id)");
		$builder->orWhere("(friend_from_request = $friend_id AND friend_to_request = $user_id)");
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return true;
		}
		return false;
	}

	public function getFriendRequestActive($user_id, $friend_id)
	{
		$builder = $this->db->table('tbl_friends');
		$builder->where("(friend_from_request = $user_id AND friend_to_request = $friend_id)");
		$builder->orWhere("(friend_from_request = $friend_id AND friend_to_request = $user_id)");
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			$result = $query->getFirstRow();
			if ($result->friend_request_status == 1) {
				return 'no';
			} else if ($result->friend_request_status == 0) {
				return 'pending';
			}
		}
		return 'yes';
	}

	public function saveFriendRequest($insert)
	{
		$builder = $this->db->table('tbl_friends');
		if (empty($insert)) {
			return false;
		}
		if ($builder->insert($insert)) {
			return true;
		}
		return false;
	}

	public function getPendingRequestsToUser($user_id = 0)
	{
		$builder = $this->db->table('tbl_friends');
		$user_id = intval($user_id);
		if ($user_id <= 0) {
			return array();
		}
		$builder->join('tbl_users', 'friend_from_request = user_id', 'left');
		$builder->select(array('user_id', "IF(user_name != '',user_name,user_email) as user_name", "IF(user_image != '',user_image,'default_pic.jpeg') as user_image"));
		$builder->where(array('friend_to_request' => $user_id, 'friend_request_status' => 0));
		$query = $builder->get();
		return $query->getResultArray();
	}

	public function getPendingRequestsByUser($user_id = 0)
	{
		$builder = $this->db->table('tbl_friends');
		$user_id = intval($user_id);
		if ($user_id <= 0) {
			return array();
		}
		$builder->join('tbl_users', 'friend_from_request = user_id', 'left');
		$builder->select(array('user_id', "IF(user_name != '',user_name,user_email) as user_name", "IF(user_image != '',user_image,'default_pic.jpeg') as user_image"));
		$builder->where(array('friend_from_request' => $user_id, 'friend_request_status' => 0));
		$query = $builder->get();
		return $query->getResultArray();
	}

	public function findFriendRequestId($user_id, $friend_id)
	{
		$builder = $this->db->table('tbl_friends');
		$user_id = intval($user_id);
		$friend_id = intval($friend_id);
		if ($user_id <= 0 || $friend_id <= 0) {
			return false;
		}
		$conditions = array(
			'friend_from_request' => $friend_id,
			'friend_to_request' => $user_id,
			'friend_request_status' => 0
		);
		$builder->where($conditions);
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			$result = $query->getFirstRow();
			return $result->friend_id;
		}
		return false;
	}

	public function updateFriendRequest($request_id, $update)
	{
		$builder = $this->db->table('tbl_friends');
		$request_id = intval($request_id);
		if (intval($request_id) < 0 || empty($update)) {
			return false;
		}
		if ($update != 2) {
			$builder->where('friend_id', $request_id);
			if ($builder->update($update)) {
				return true;
			}
		} else if ($builder->delete(array('friend_id', $request_id))) {
			return true;
		}
		return false;
	}

	public function getEventUsers($event_id, $type = 1)
	{
		$builder = $this->db->table('tbl_event_to_users');
		$builder->join('tbl_users', 'evnt_user_id = user_id', 'left');
		$builder->select(array('user_id', "IF(user_name != '',user_name,user_email) as user_name", "IF(user_image != '',user_image,'default_pic.jpeg') as user_image"));
		$builder->where(array('evnt_event_id' => $event_id, 'evnt_type' => $type));
		$query = $builder->get();
		return $query->getResultArray();
	}

	public function saveEventUser($insert, $type)
	{
		$builder = $this->db->table('tbl_event_to_users');
		if (empty($insert)) {
			return false;
		}
		if ($type == 'insert') {
			if ($builder->insert($insert)) {
				return true;
			}
		} else {
			if ($builder->update(array('evnt_type' => $insert['evnt_type']), array('evnt_event_id' => $insert['evnt_event_id'], 'evnt_user_id' => $insert['evnt_user_id']))) {
				return true;
			}
		}
		return false;
	}

	public function saveEventMessage($insert)
	{
		$builder = $this->db->table('tbl_event_message');
		if (empty($insert)) {
			return false;
		}
		if ($builder->insert($insert)) {
			return true;
		}
		return false;
	}

	public function getEventMessage($event_id, $limit = 25)
	{
		$builder = $this->db->table('tbl_event_message');
		$response = array();
		$limit = intval($limit);
		$event_id = intval($event_id);
		if ($event_id <= 0) {
			return $response;
		}
		$builder->select(array('event_message_description as message', "IF(user_name != '',user_name,user_email) as user_name", "IF(user_image != '',user_image,'default_pic.jpeg') as user_image", 'event_message_create_user_time'));
		$builder->join('tbl_users', 'event_message_user_id = user_id', 'left');
		$builder->limit($limit);
		$builder->orderBy('event_message_date_added', 'DESC');
		$builder->where(array('event_message_event_id' => $event_id));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			$results = $query->getResultArray();
			krsort($results);
			foreach ($results as $result) {
				$response[] = $result;
			}
		}
		return $response;
	}

	public function getVisitorFriends($user_id, $visitor_id)
	{
		$builder = $this->db->table('tbl_users');
		$users_ids = array_merge($this->findUsersFriendIds($user_id, 1), array($user_id));
		$friends_ids = '(' . implode(',', $users_ids) . ')';
		$pending_ids = $this->findUsersFriendIds($user_id, 0);
		$pending_ids = '(' . implode(',', (!empty($pending_ids) ? $pending_ids : array(0))) . ')';
		$visitor_friend_ids = $this->findUsersFriendIds($visitor_id, 1);
		if (empty($visitor_friend_ids)) {
			return array();
		}
		$builder->select(
			array(
				'user_id',
				"IF(user_name != '',user_name,user_email) as user_name",
				"IF(user_image != '',user_image,'default_pic.jpeg') as user_image",
				"CASE
										WHEN user_id IN $friends_ids THEN 'no'
										WHEN user_id IN $pending_ids THEN 'pending'
										ELSE 'yes'
									END
								 as request_active"
			)
		);
		$builder->whereIn('user_id', $visitor_friend_ids);
		$builder->orderBy('user_name', 'asc');
		$builder->where(array('user_status' => 1));
		$query = $builder->get();
		return $query->getResultArray();
	}

	public function getSports($ids)
	{
		$builder = $this->db->table('tbl_sports_category');
		if (empty($ids) || $ids === null) {
			return array();
		}
		$ids = json_decode($ids);
		if (empty($ids) || !is_array($ids)) {
			return array();
		}
		$builder->select(array('category_name as selected_sports', 'category_icon'));
		$builder->whereIn('category_id', $ids);
		$builder->orderBy('category_name', 'asc');
		$builder->where(array('category_status' => 1));
		$query = $builder->get();
		return $query->getResultArray();
	}

	public function getSportsArray($ids)
	{
		$sports  = array();
		if (empty($ids)) {
			return $sports;
		}
		$ids = json_decode($ids);
		foreach ($ids as $id) {
			$sports[]['id'] = $id;
		}
		return $sports;
	}

	public function getEventImages($user_id)
	{
		$builder = $this->db->table('tbl_events');
		$builder->select(array('event_image'));
		$builder->where(array('event_user_id' => $user_id, 'event_image !=' => ''));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return $query->getResultArray();
		}
		return array();
	}

	public function findEventsForNotification()
	{
		$builder = $this->db->table('tbl_events');
		$date = date('Y-m-d H:i:s');
		$conditions = array(
			'event_start_date >=' => date('Y-m-d H:i:s', timestamp: strtotime("$date - 2 hours")),
			'event_start_date <=' => $date,
			'event_status' => 1
		);
		$builder->select(array('event_id', 'event_title'));
		$builder->where($conditions);
		$query = $builder->get();
		return $query->getResult();
	}

	public function findUsersForNotification($event_id, $evnt_type = 2)
	{
		$builder = $this->db->table('tbl_event_to_users');
		$builder->select(array('evnt_user_id'));
		$builder->where(array('evnt_event_id' => $event_id, 'evnt_type' => $evnt_type));
		$query = $builder->get();
		return $query->getResult();
	}

	public function getUserNotificationCount($user_id, $request_time)
	{
		$builder = $this->db->table('tbl_user_notification');
		$count = 0;
		if ($user_id <= 0) {
			return $count;
		}
		$builder->select(array('COUNT(notification_id) as total_notification'));
		// 2016-01-23, Upwork
		$query = $builder->where(array('notification_user_id' => $user_id, 'notification_read_status' => 0, 'notification_date_effective  <' => $request_time));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			$result = $query->getFirstRow();
			$count = $result->total_notification;
		}
		return $count;
	}

	public function getUserNotifications($user_id, $request_time)
	{
		$builder = $this->db->table('tbl_user_notification');
		$notifications = array();
		$builder->select(array('user_name', 'notification_type', 'notification_message', 'notification_type_id', 'notification_send_by_id', 'notification_read_status ', "IF(user_image != '',user_image,'default_pic.jpeg') as user_image"));
		$builder->join('tbl_users', 'tbl_users.user_id=tbl_user_notification.notification_send_by_id', 'left');
		$builder->orderBy("notification_date_added", "desc");
		$builder->limit(20);
		$builder->where(array('notification_user_id' => $user_id, 'notification_date_effective  <' => $request_time));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			$builder->where(array('notification_user_id' => $user_id, 'notification_read_status' => 0, 'notification_date_effective  <' => $request_time));
			$notifications = $query->getResultArray();
			//update notification read status
			$update['notification_read_status'] = 1;
			$builder->where(array('notification_user_id' => $user_id, 'notification_read_status' => 0, 'notification_date_effective  <' => $request_time));
			$builder->update($update);
		}
		return $notifications;
	}

	public function saveUserNotification($insert)
	{
		$builder = $this->db->table('tbl_user_notification');
		if (empty($insert)) {
			return false;
		}
		if ($builder->insert($insert)) {
			return true;
		}
		return false;
	}
	/*2016-01-23, Upwork add this for rating notificioans*/
	public function isAlreadySendRatingNotificationWithThisEvent($user_id, $event_id)
	{
		$builder = $this->db->table('tbl_user_notification');
		$user_id = intval($user_id);
		$event_id = intval($event_id);
		if ($user_id <= 0 || $event_id <= 0) {
			return false;
		}
		$builder->where("(notification_user_id = $user_id AND notification_type_id = $event_id AND notification_type = 'event_rating')");
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return true;
		}
		return false;
	}

	public function getEventSaveStatus($event_id, $user_id)
	{
		$builder = $this->db->table('tbl_save_events');
		if ($user_id <= 0) {
			return 0;
		}
		$builder->where(array('save_events_user_id' => $user_id, 'save_events_event_id' => $event_id));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			return 1;
		}
		return 0;
	}

	public function getFriendRequestCount($user_id)
	{
		$builder = $this->db->table('tbl_friends');
		$count = 0;
		if ($user_id <= 0) {
			return $count;
		}
		$builder->select(array('COUNT(friend_id) as total_request'));
		$builder->where(array('friend_to_request' => $user_id, 'friend_request_status' => 0));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			$result = $query->getFirstRow();
			$count = $result->total_request;
		}
		return $count;
	}

	public function deleteUserEventAndUserSaveEvent($user_id, $event_id)
	{
		$delete1 = $this->db->table('tbl_save_events')->delete(array('save_events_user_id' => $user_id, 'save_events_event_id' => $event_id));
		$delete2 = $this->db->table('tbl_events')->delete(array('event_user_id' => $user_id, 'event_id' => $event_id));

		if ($delete1 || $delete2) {
			return true;
		}
		return false;
	}

	public function deleteUserEvent($user_id, $event_id)
	{
		$builder = $this->db->table('tbl_save_events');
		if ($builder->delete(array('save_events_user_id' => $user_id, 'save_events_event_id' => $event_id))) {
			return true;
		}
		return false;
	}

	/* public functions for user rating module */

	public function getUserAvgRating($user_id)
	{
		$builder = $this->db->table('tbl_user_rating');
		$builder->select(array("AVG((skill_rate + sportmanship_rate + reliability_rate)/3) as rating"));
		$builder->where(array('rating_for_user_id' => $user_id));
		$query = $builder->get();
		if ($query->getNumRows() > 0) {
			$data =  $query->getFirstRow();
			return $data->rating;
		}
		return '';
	}

	public function saveUserRating($insert, $action_type)
	{
		$builder = $this->db->table('tbl_user_rating');
		if (empty($insert)) {
			return false;
		}
		if ($action_type == 0) {
			if ($builder->insert($insert)) {
				return true;
			}
		} else {
			if ($builder->update(array('skill_rate' => $insert['skill_rate'], 'sportmanship_rate' => $insert['sportmanship_rate'], 'reliability_rate' => $insert['reliability_rate'], 'rating_comment' => $insert['rating_comment']), array('rating_for_user_id' => $insert['rating_for_user_id'], 'rating_by_user_id' => $insert['rating_by_user_id']))) {
				return true;
			}
		}
		return false;
	}

	public function getAllRatings($user_id)
	{
		$ratings = array();
		$builder = $this->db->table('tbl_user_rating');
		$builder->select(array('skill_rate', 'sportmanship_rate', 'reliability_rate', 'rating_comment', 'rating_id', 'rating_by_user_id as user_id', "IF(user_name != '',user_name,user_email) as user_name", "IF(user_image != '',user_image,'default_pic.jpeg') as user_image", 'rating_added'));
		$builder->join('tbl_users', 'tbl_users.user_id=tbl_user_rating.rating_by_user_id', 'left');
		$builder->orderBy("rating_added", "desc");
		$builder->limit(20);
		$builder->where(array('rating_for_user_id' => $user_id));
		$query = $builder->get();
		$ratings = $query->getResultArray();
		return $ratings;
	}

	public function getRatingDetail($for_user_id, $by_user_id)
	{
		$rating = array();
		$builder = $this->db->table('tbl_user_rating');
		$builder->select(array('skill_rate', 'sportmanship_rate', 'reliability_rate', 'rating_comment', 'rating_id', 'rating_by_user_id as user_id', "IF(user_name != '',user_name,user_email) as user_name", "IF(user_image != '',user_image,'default_pic.jpeg') as user_image"));
		$builder->join('tbl_users', 'tbl_users.user_id=tbl_user_rating.rating_by_user_id', 'left');
		$builder->orderBy("rating_added", "desc");
		$builder->where(array('rating_for_user_id' => $for_user_id, 'rating_by_user_id' => $by_user_id));
		$query = $builder->get();
		$notifications = $query->getResultArray();

		if ($query->getNumRows() > 0) {
			$data =  $query->getFirstRow();
			$rating['rating_id'] = $data->rating_id;
			$rating['skill_rate'] = $data->skill_rate;
			$rating['sportmanship_rate'] = $data->sportmanship_rate;
			$rating['reliability_rate'] = $data->reliability_rate;
			$rating['rating_comment'] = $data->rating_comment;
			$rating['user_id'] = $data->user_id;
			$rating['user_name'] = $data->user_name;
			$rating['user_image'] = $data->user_image;
			return $rating;
		}
		return false;
	}

	public function findCompleteEvents()
	{
		$date = date('Y-m-d H:i:s');
		$builder = $this->db->table('tbl_events');
		$conditions = array(
			'event_end_date <=' => $date,
			'event_status' => 1
		);
		$builder->select(array('event_id', 'event_title'));
		$builder->where($conditions);
		$query = $builder->get();
		$results = $query->getResult();
		if (!empty($results)) {
			$builder->update(array('event_status' => 2), $conditions);
		}
		return $results;
	}

	public function deleteCompletedEvents()
	{
		$date = date('Y-m-d H:i:s');
		$conditions = array(
			'event_end_date >=' => date('Y-m-d H:i:s', strtotime("$date - 3 hours")),
			'event_status' => 2
		);
		$this->db->table('tbl_events')->delete($conditions);
		return true;
	}
}

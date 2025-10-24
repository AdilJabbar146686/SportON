<?php

namespace App\Models\Admin;

use CodeIgniter\Model;

class UserModel extends Model {

	protected $table = 'tbl_users';
	protected $primaryKey = 'user_id';
	protected $returnType = 'object';
	protected $useTimestamps = false;

	public function findAllUsers() {
		return $this->orderBy('user_added', 'desc')->findAll();
	}
}


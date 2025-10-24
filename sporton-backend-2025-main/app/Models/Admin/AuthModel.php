<?php

namespace App\Models\Admin;

use CodeIgniter\Model;

class AuthModel extends Model
{

	protected $table = 'tbl_admin';
	protected $primaryKey = 'admin_id';
	protected $returnType = 'object';
	protected $useTimestamps = false;

	public function isValidLogin($uemail, $upassword)
	{
		$condition = [
			'admin_email' => $uemail,
			'admin_password' => md5($upassword)
		];
		return $this->where($condition)->first();
	}

	public function getUniqueToken()
	{
		$token = getRandomPassword(25);
		$query = $this->db->table('tbl_rmpassword')->where('rmpassword_token', md5($token))->get();
		if ($query->getNumRows() <= 0) {
			return $token;
		} else {
			return $this->getUniqueToken();
		}
	}

	public function saveRemeberMe($row)
	{
		$this->db->table('tbl_rmpassword')->insert($row);
		return true;
	}

	public function findCookeUser($token)
	{
		// Remove all tokens for previous dates
		$this->db->table('tbl_rmpassword')->where('rmpassword_expire <', date('Y-m-d H:i:s'))->delete();
		return $this->db->table('tbl_rmpassword')->where('rmpassword_token', md5($token))->get()->getFirstRow();
	}

	public function getAdminByEmail($email)
	{
		if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
			return false;
		}
		return $this->where('admin_email', $email)->first();
	}

	public function deleteCookeData($rmpassword_id)
	{
		$rmpassword_id = intval($rmpassword_id);
		if ($rmpassword_id < 0) {
			return false;
		}
		// Remove token for this browser
		$this->db->table('tbl_rmpassword')->where('rmpassword_id', $rmpassword_id)->delete();
		return true;
	}

	public function getAdminByToken($token)
	{
		return $this->where(['admin_token' => md5($token), 'admin_token_expire >' => date('Y-m-d H:i:s')])->first();
	}
}

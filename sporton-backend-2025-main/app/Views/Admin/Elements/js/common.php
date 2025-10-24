<script src="<?= base_url('assets/admin/js/jquery.min.js') ?>"></script>
<script src="<?= base_url('assets/admin/js/jquery-ui-1.10.3.min.js') ?>"></script>
<script src="<?= base_url('assets/admin/js/bootstrap.min.js') ?>"></script>
<script src="<?= base_url('assets/admin/js/jquery.validate.js') ?>"></script>
<script src="<?= base_url('assets/admin/js/app.js') ?>"></script>

<?php


// add_common_js($common_js);
// echo put_headers_js();		
if (!empty($pageJSPath) && $pageJSPath != "") {
	echo view($pageJSPath);
}

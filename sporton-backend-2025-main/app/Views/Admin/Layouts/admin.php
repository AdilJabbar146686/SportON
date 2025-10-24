<html class="bg-black">

<head>
	<meta charset="UTF-8">
	<title>Admin Panel</title>
	<meta http-equiv="X-UA-Compatible" content="IE=edge">
	<meta content="width=device-width, initial-scale=1.0" name="viewport" />
	<meta http-equiv="Content-type" content="text/html; charset=utf-8">
	<meta content="" name="description" />
	<meta content="" name="author" />

	<?= $this->include('Admin/Elements/css/common'); ?>
	<?= $this->include('Admin/Elements/js/common'); ?>
	<script type="text/javascript">
		var base_url = '<?= base_url(); ?>';
	</script>
</head>

<body class="skin-blue" style="min-height: 800px;">
	<?= $this->include('Admin/Elements/header'); ?>
	<div class="wrapper row-offcanvas row-offcanvas-left">
		<?= $this->include('Admin/Elements/sidebar'); ?>
		<?= $this->renderSection('content') ?>
		<?php if (!empty($pagePath) && $pagePath != "") {
			// echo view($pagePath);
		}
		?>
	</div>
</body>

</html>

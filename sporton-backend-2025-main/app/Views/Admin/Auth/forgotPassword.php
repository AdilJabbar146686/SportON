	<div class="form-box" id="login-box">
            <div class="header">Forgot Password</div>
            <form action="<?php echo base_url().'admin/auth/forgotPassword'; ?>" method="post" id="adminForgot">
                <div class="body bg-gray">
				<?php if(session()->getFlashdata('error')): ?>
					<div class="alert alert-danger alert-dismissable">
						<i class="fa fa-ban"></i>
						<button aria-hidden="true" data-dismiss="alert" class="close" type="button">&#10006</button>
						<b>Error! </b><?php echo session()->getFlashdata('error'); ?>
					</div>
				<?php endif; ?>
				<?php if(session()->getFlashdata('success')):?>
					<div class="alert alert-success alert-dismissable">
						<i class="fa fa-check"></i>
						<button aria-hidden="true" data-dismiss="alert" class="close" type="button">&#10006</button>
						<b>Success! </b><?php echo session()->getFlashdata('success'); ?></p>
					</div>
				<?php endif; ?>
				<?php if(validation_errors()!=""){ echo validation_errors(); } ?>
                    <div class="form-group">
                        <input type="text" name="uemail" class="form-control required" placeholder="Email Address"/>
                    </div>
                </div>
                <div class="footer">                                                               
                    <button type="submit" class="btn bg-olive btn-block">Submit</button>
					<p>Login to your account <a href="<?php echo base_url().'admin/auth/login'; ?>">Click here</a></p>
                </div>
            </form>
      </div>
<script type="text/javascript" >
$(document).ready(function(){
	$("#adminForgot").validate({
		rules: { 
			'uemail': { email: true }
		},
			
	});
});
</script>

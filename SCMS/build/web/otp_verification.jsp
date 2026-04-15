<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8"/>
<meta name="viewport" content="width=device-width, initial-scale=1.0"/>
<title>OTP Verification | TIP-SC</title>

<link rel="stylesheet" href="<%= request.getContextPath() %>/CSS/scms_styles.css">
<link rel="preconnect" href="https://fonts.googleapis.com"/>
<link rel="preconnect" href="https://fonts.gstatic.com" crossorigin/>
<link href="https://fonts.googleapis.com/css2?family=Afacad+Flux:wght@100..1000&display=swap" rel="stylesheet"/>
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.1/css/all.min.css"/>

<script>
function checkStatus(){
    fetch("VerifyOTPServlet?action=status")
    .then(response => response.text())
    .then(data => {
        if(data === "VERIFIED"){
            window.location = "email_verified.jsp";
        }
    });
}

setInterval(checkStatus, 5000);
</script>
</head>
<body>

<h2>Enter OTP</h2>

<form action="VerifyOTPServlet" method="post">
    <input type="text" name="otp" required>
    <button type="submit">Verify</button>
</form>

<p>Waiting for verification...</p>

</body>
</html>
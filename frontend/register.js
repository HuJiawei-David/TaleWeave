// register.js

document.getElementById("registerButton").addEventListener("click", async () => {
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;
    const name = document.getElementById("name").value.trim();
    const phone = document.getElementById("phone").value.trim();
    const email = document.getElementById("email").value.trim();
    const address = document.getElementById("address").value.trim();

    // 简单的验证
    if (!username || !password || !confirmPassword || !name || !phone || !email || !address) {
        displayError("请填写所有字段");
        return;
    }

    if (password !== confirmPassword) {
        displayError("两次输入的密码不一致");
        return;
    }

    try {
        const response = await fetch("http://localhost:8080/user/register", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: new URLSearchParams({
                username,
                password,
                name,
                phone,
                email,
                address
            })
        });

        const result = await response.text();
        if (response.ok) {
            alert("注册成功，请登录");
            window.location.href = "index.html"; // 跳转回登录页面
        } else {
            displayError("注册失败: " + result);
        }
    } catch (error) {
        displayError("注册请求失败: " + error.message);
    }
});

document.getElementById("backButton").addEventListener("click", () => {
    window.location.href = "index.html"; // 返回登录页面
});

function displayError(message) {
    const errorMessageDiv = document.getElementById("error-message");
    errorMessageDiv.innerText = message;
    setTimeout(() => {
        errorMessageDiv.innerText = "";
    }, 5000);
}

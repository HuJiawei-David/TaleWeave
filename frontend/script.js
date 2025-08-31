// script.js

// 后端 API 路径
const loginApiUrl = "http://localhost:8080/user/login";
const postUploadApiUrl = "http://localhost:8080/post/upload";
const getAllPostsApiUrl = "http://localhost:8080/post/all";
const getAudioApiUrl = "http://localhost:8080/post/audio/";

// 登录逻辑
document.getElementById("loginButton").addEventListener("click", async () => {
    const username = document.getElementById("username").value.trim();
    const password = document.getElementById("password").value;

    if (!username || !password) {
        displayError("请输入用户名和密码");
        return;
    }

    try {
        const response = await fetch(loginApiUrl, {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: new URLSearchParams({ username, password })
        });

        const result = await response.text();
        if (response.ok) {
            // 假设后端返回JWT Token或其他认证信息
            // 这里简单地隐藏登录界面并显示上传界面
            document.getElementById("login-container").style.display = "none";
            document.getElementById("upload-container").style.display = "block";
            loadAudioList(); // 加载音频列表
        } else {
            displayError("登录失败: " + result);
            document.getElementById("username").value = "";
            document.getElementById("password").value = "";
        }
    } catch (error) {
        displayError("登录请求失败: " + error.message);
    }
});

// 注册按钮逻辑
document.getElementById("registerButton").addEventListener("click", () => {
    window.location.href = "register.html"; // 跳转到注册页面
});

// 上传 Post 的逻辑
document.getElementById("postButton").addEventListener("click", async () => {
    const title = document.getElementById("title").value.trim();
    const description = document.getElementById("description").value.trim();
    const file = document.getElementById("file").files[0];

    if (!title || !description || !file) {
        alert("Please fill in all fields and select a file.");
        return;
    }

    const formData = new FormData();
    formData.append("title", title);
    formData.append("description", description);
    formData.append("file", file);

    try {
        const response = await fetch(postUploadApiUrl, {
            method: "POST",
            body: formData
        });

        const result = await response.text();
        if (response.ok) {
            alert("Post uploaded successfully!");
            // 重置表单
            document.getElementById("title").value = "";
            document.getElementById("description").value = "";
            document.getElementById("file").value = "";
            loadAudioList(); // 重新加载音频列表
        } else {
            alert("Failed to upload post: " + result);
        }
    } catch (error) {
        alert("Upload failed: " + error.message);
    }
});

// 加载音频列表
async function loadAudioList() {
    try {
        const response = await fetch(getAllPostsApiUrl);
        if (response.ok) {
            const posts = await response.json();
            const audioList = document.getElementById("audioList");
            audioList.innerHTML = ""; // 清空当前列表

            posts.forEach(post => {
                const listItem = document.createElement("li");
                const audioLink = document.createElement("a");
                audioLink.href = getAudioApiUrl + post.id; // 指向音频流的地址
                audioLink.textContent = `${post.title} - ${post.description}`;
                audioLink.target = "_blank"; // 在新标签页打开音频

                listItem.appendChild(audioLink);
                audioList.appendChild(listItem);
            });
        } else {
            alert("Failed to load audio list");
        }
    } catch (error) {
        alert("Error loading audio list: " + error.message);
    }
}

function displayError(message) {
    const errorMessageDiv = document.getElementById("error-message");
    errorMessageDiv.innerText = message;
    setTimeout(() => {
        errorMessageDiv.innerText = "";
    }, 5000);
}

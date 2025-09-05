```vue
<template>
  <div class="container">
    <!-- 左侧导航栏 -->
    <div class="sidebar">
      <div class="logo">大郑王朝</div>
      <div
          class="nav-item"
          :class="{ active: activeSidebar === '攻略中心' }"
          @click="setActiveSidebar('攻略中心')"
      >
        <el-icon><Reading/></el-icon>
        <span>攻略中心</span>
      </div>
      <div
          class="nav-item"
          :class="{ active: activeSidebar === '发布攻略' }"
          @click="setActiveSidebar('发布攻略'); navTo('/manager/introduction')"
      >
        <el-icon><Plus /></el-icon>
        <span>发布攻略</span>
      </div>
      <div
          class="nav-item"
          :class="{ active: activeSidebar === '消息' }"
          @click="setActiveSidebar('消息')"
      >
        <el-icon><Bell /></el-icon>
        <span>消息</span>
      </div>
      <div
          class="nav-item"
          :class="{ active: activeSidebar === 'AI助手' }"
          @click="setActiveSidebar('AI助手')"
      >
        <el-icon><ChatDotRound /></el-icon>
        <span>AI助手</span>
      </div>
      <div v-if="data.user.role !== 'ADMIN' && data.user.role !== 'USER'" class="nav-item2">
        <el-button @click="navTo('/login')" style="background-color: #ff3b30; color: #ffffff; border-radius: 20px; width: 150px; height: 50px; font-size: 20px; font-family: 'Agency FB'">登录</el-button>
      </div>
      <div v-else style="display: flex; align-items: center; margin-left: 20px; cursor: pointer" @click="navTo('/manager/person')">
        <img v-if="data.user?.avatar" :src="data.user?.avatar" style="width: 30px; height: 30px; border-radius: 50%;" />
        <span style="margin-left: 5px; color: #ffffff">{{ data.user.name }}</span>
      </div>
    </div>

    <!-- 主内容区域 -->
    <div class="main-content" v-if="activeSidebar === '攻略中心'">
      <!-- 轮播图 -->
      <div class="carousel-wrapper">
        <el-carousel height="400px">
          <el-carousel-item v-for="item in data.carouselData" :key="item">
            <img :src="item" alt="" class="carousel-img" />
          </el-carousel-item>
        </el-carousel>
      </div>

      <!-- 攻略内容（卡片式布局） -->
      <div class="notes-section">
        <div style="display: flex; flex-direction: row">
          <div class="nav-item" :class="{ active: activeNav === '全部' }" @click="setActiveNav('全部')">全部</div>
          <div class="nav-item" v-for="item in data.category" :class="{ active: activeNav === item.categoryTitle }" @click="setActiveNav(item.categoryTitle); selectCategory(item.categoryTitle)">{{ item.categoryTitle }}</div>
        </div>
        <!-- 真正数据渲染 -->
        <div class="notes-list">
          <div class="note-card" v-for="item in data.introductionData" :key="item.id" @click="navTo('/front/introductionDetail?id=' + item.id)">
            <img :src="item.img" class="note-img" />
            <div class="note-content">
              <div class="note-title">{{ item.title }}</div>
              <div class="note-meta">
                <img :src="item.userAvatar" class="user-avatar" />
                <span class="user-name">{{ item.userName }}</span>
                <span class="time">{{ item.time }}</span>
                <div class="like-wrapper">
                  <el-icon><View /></el-icon>
                  <span>1万+</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <!-- AI助手页面 -->
    <div class="chat-wrapper" v-if="activeSidebar === 'AI助手'">
      <!-- 调试用静态文本 -->
      <div style="color: white; font-size: 24px; margin-bottom: 20px;">AI助手页面</div>
      <div class="chat-box">
        <div
            v-for="(msg, index) in chatList"
            :key="index"
            :class="['chat-message', msg.sender === 'user' ? 'user' : 'bot']">
          <div class="chat-bubble">{{ msg.text }}</div>
        </div>
      </div>
      <div class="chat-input">
        <input v-model="userInput" @keyup.enter="sendMessage" placeholder="请输入内容..." />
        <el-button type="primary" @click="sendMessage">发送</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, computed, onMounted, ref } from "vue";
import { ElMessage } from "element-plus";
import request from "@/utils/request.js";
import lunbo1 from "@/assets/img/lunbo1.jpg";
import lunbo2 from "@/assets/img/lunbo2.jpg";
import lunbo3 from "@/assets/img/lunbo3.jpg";
import lunbo4 from "@/assets/img/lunbo4.jpg";

// 数据
const data = reactive({
  user: JSON.parse(localStorage.getItem("code_user") || "{}"),
  introductionData: [],
  carouselData: [lunbo1, lunbo2, lunbo3, lunbo4],
  category: []
});

// 左侧导航栏选中状态
const activeSidebar = ref("攻略中心");
const setActiveSidebar = (item) => {
  activeSidebar.value = item;
  console.log("Active Sidebar:", activeSidebar.value); // 调试日志
};

// 顶部导航栏选中状态
const activeNav = ref("全部");
const setActiveNav = (nav) => {
  activeNav.value = nav;
};

// 瀑布流分列
const waterfallColumns = computed(() => {
  const columns = [[], [], []]; // 分为3列
  data.introductionData.forEach((item, index) => {
    columns[index % 3].push(item);
  });
  return columns;
});

// 加载攻略数据
const loadIntroduction = () => {
  request.get("/introduction/selectAll").then((res) => {
    if (res.code === "200") {
      data.introductionData = res.data;
    } else {
      ElMessage.error(res.msg);
    }
  });
};
const loadCategory = () => {
  request.get("/introduction/selectCategory").then((res) => {
    if (res.code === "200") {
      data.category = res.data;
    } else {
      ElMessage.error(res.msg);
    }
  });
};
onMounted(() => {
  loadIntroduction();
  loadCategory();
});

// 跳转函数
const navTo = (url) => {
  location.href = url;
};

// 退出登录
const logout = () => {
  localStorage.removeItem("code_user");
  location.href = "/login";
};

const selectCategory = (category) => {
  if (category !== '全部') {
    request.get('/introduction/selectAll', {
      params: { category }
    }).then(res => {
      if (res.code === '200') {
        data.introductionData = res.data;
      } else {
        ElMessage.error(res.msg);
      }
    });
  } else {
    loadIntroduction(); // 恢复全部数据
  }
};

// AI助手聊天逻辑
const chatList = ref([
  { sender: 'bot', text: '你好，我是AI助手，请问有什么可以帮您？' }
]);
const userInput = ref('');

const sendMessage = async () => {
  if (!userInput.value.trim()) {
    ElMessage.warning("请输入消息内容");
    return;
  }

  // 添加用户消息到聊天列表
  const userMessage = userInput.value;
  chatList.value.push({ sender: 'user', text: userMessage });

  try {
    // 调用 /ai/message 接口
    const response = await request.post('/ai/message', {
      message: userMessage
    });

    if (response.code === '200') {
      // 添加 AI 回复到聊天列表
      chatList.value.push({ sender: 'bot', text: response.data });
    } else {
      ElMessage.error(response.msg || 'AI助手响应失败');
      chatList.value.push({ sender: 'bot', text: response.msg || 'AI助手响应失败' });
    }
  } catch (error) {
    console.error('AI接口调用失败:', error);
    ElMessage.error('无法连接到AI服务，请稍后重试');
    chatList.value.push({ sender: 'bot', text: '抱歉，服务暂时不可用，请稍后重试。' });
  }

  // 清空输入框
  userInput.value = '';
  console.log("Chat List:", chatList.value); // 调试日志
};
</script>

<style scoped>
.container {
  display: flex;
  min-height: 100vh;
  background-color: #1a1a1a; /* 深色背景 */
}

/* 左侧导航栏 */
.sidebar {
  width: 230px;
  background-color: #222222;
  display: flex;
  flex-direction: column;
  padding: 20px 0;
  position: fixed;
  height: 100vh;
  z-index: 10;
}

.logo {
  width: 80px;
  font-size: 18px;
  color: #ffffff;
  background-color: #ff3b30;
  border-radius: 20px;
  padding: 4px 4px;
  margin-bottom: 30px;
  font-weight: bold;
  text-align: center;
  white-space: nowrap;
  margin-left: 15px;
}

.nav-item {
  display: flex;
  padding-left: 20px;
  align-items: center;
  gap: 10px;
  user-select: none;
  color: #ffffff;
  margin-bottom: 30px;
  cursor: pointer;
  opacity: 0.7;
  transition: opacity 0.3s;
  font-size: 19px;
}

.nav-item2 {
  display: flex;
  flex-direction: row;
  padding-left: 20px;
  align-items: center;
  gap: 10px;
  color: #ffffff;
  margin-bottom: 30px;
  cursor: pointer;
  opacity: 1;
  transition: opacity 0.3s;
  font-size: 19px;
  user-select: none;
}

.nav-item .el-icon {
  font-size: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  top: 1px;
}

.nav-item span {
  font-size: inherit;
  font-family: "Arial", sans-serif;
  font-weight: 500;
  user-select: none;
}

.nav-item:hover,
.nav-item.active {
  opacity: 1;
  user-select: none;
}

/* 主内容区域 */
.main-content {
  flex: 1;
  margin-left: 230px;
  padding: 20px;
  overflow-y: auto;
}

/* 轮播图 */
.carousel-wrapper {
  margin-bottom: 20px;
}

.carousel-img {
  width: 100%;
  height: 400px;
  object-fit: cover;
  border-radius: 10px;
}

/* 攻略内容 */
.notes-section {
  margin-bottom: 40px;
}

.notes-list {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
}

.note-card {
  width: calc(33.33% - 14px);
  background: #2a2a2a;
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s;
}

.note-card:hover {
  transform: translateY(-5px);
}

.note-img {
  width: 100%;
  height: 200px;
  object-fit: cover;
}

.note-content {
  padding: 10px;
}

.note-title {
  font-size: 16px;
  color: #ffffff;
  font-weight: bold;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.note-meta {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #cccccc;
  font-size: 12px;
}

.user-avatar {
  width: 24px;
  height: 24px;
  border-radius: 50%;
}

.user-name {
  flex: 1;
}

.time {
  color: #999999;
}

.like-wrapper {
  display: flex;
  align-items: center;
  gap: 5px;
}

/* AI助手样式 */
.chat-wrapper {
  flex: 1;
  margin-left: 230px;
  padding: 20px;
  background-color: #1a1a1a;
  color: white;
  min-height: calc(100vh - 40px);
  display: flex;
  flex-direction: column;
  position: relative; /* 确保输入框定位相对容器 */
}

.chat-box {
  flex: 1;
  overflow-y: auto;
  padding: 10px;
  background-color: #222222;
  border-radius: 10px;
  margin-bottom: 80px; /* 为输入框留出空间 */
}

.chat-message {
  display: flex;
  margin-bottom: 15px;
}

.chat-message.bot {
  justify-content: flex-start;
}

.chat-message.user {
  justify-content: flex-end;
}

.chat-bubble {
  max-width: 60%;
  padding: 10px 15px;
  border-radius: 15px;
  background-color: #444;
  color: white;
  word-wrap: break-word;
}

.chat-message.user .chat-bubble {
  background-color: #409eff;
  color: white;
}

.chat-input {
  position: sticky;
  bottom: 20px;
  display: flex;
  gap: 10px;
  padding: 10px;
  background-color: #1a1a1a;
  border-top: 1px solid #333;
  z-index: 10;
}

.chat-input input {
  flex: 1;
  padding: 10px;
  border-radius: 5px;
  border: none;
  font-size: 16px;
  background-color: #333;
  color: white;
}

.chat-input input::placeholder {
  color: #cccccc;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .sidebar {
    width: 60px;
  }

  .main-content,
  .chat-wrapper {
    margin-left: 60px;
  }

  .note-card {
    width: calc(50% - 10px);
  }

  .chat-box {
    padding: 5px;
    margin-bottom: 60px; /* 调整小屏幕下的输入框空间 */
  }

  .chat-input {
    bottom: 10px;
    padding: 5px;
  }

  .chat-bubble {
    max-width: 80%;
  }
}
</style>
```
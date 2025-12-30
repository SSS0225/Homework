const axios = require('axios');

// 创建axios实例
const instance = axios.create({
  baseURL: 'http://localhost:3001/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// 测试用户注册
async function testRegister() {
  try {
    console.log('发起注册请求...');
    const response = await instance.post('/user/register', {
      username: 'testuser_frontend',
      password: '123456',
      email: 'test@example.com',
      name: 'Test User',
      studentId: '20240001',
      phone: '13800138000'
    });
    console.log('注册成功:', response.data);
    return response.data.data;
  } catch (error) {
    console.error('注册失败:', error.response ? error.response.data : error.message);
    console.error('请求配置:', error.config);
    if (error.response) {
      console.error('响应状态:', error.response.status);
      console.error('响应头:', error.response.headers);
      console.error('响应数据:', error.response.data);
    } else if (error.request) {
      console.error('请求数据:', error.request);
    } else {
      console.error('错误信息:', error.message);
    }
    throw error;
  }
}

// 测试用户登录
async function testLogin(username, password) {
  try {
    const response = await instance.post('/user/login', {
      username: username,
      password: password
    });
    console.log('登录成功:', response.data);
    return response.data.data.token;
  } catch (error) {
    console.error('登录失败:', error.response ? error.response.data : error.message);
    throw error;
  }
}

// 测试获取用户信息
async function testGetUserInfo(token) {
  try {
    const response = await instance.get('/user/info', {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    });
    console.log('获取用户信息成功:', response.data);
  } catch (error) {
    console.error('获取用户信息失败:', error.response ? error.response.data : error.message);
    throw error;
  }
}

// 运行测试
async function runTests() {
  try {
    console.log('=== 测试前端与后端通信 ===');
    
    // 测试注册
    const user = await testRegister();
    console.log('\n');
    
    // 测试登录
    const token = await testLogin(user.username, '123456');
    console.log('\n');
    
    // 测试获取用户信息
    await testGetUserInfo(token);
    
    console.log('\n=== 所有测试都成功了！前端与后端通信正常 ===');
  } catch (error) {
    console.error('\n=== 测试失败！前端与后端通信存在问题 ===');
  }
}

runTests();
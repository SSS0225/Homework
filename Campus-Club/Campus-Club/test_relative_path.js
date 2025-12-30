// 测试使用相对路径的前端代理是否正常工作
const axios = require('axios');

// 配置
const PROXY_BASE_URL = 'http://localhost:3011';
const API_KEY = '6d67968ef612c5428c1d103f50783058.uLt76QJbW8Z30tP7';

// 测试函数
async function testRelativePath() {
  console.log('测试使用相对路径的前端代理...');
  console.log('代理基础地址:', PROXY_BASE_URL);
  
  try {
    const response = await axios.post(`${PROXY_BASE_URL}/ai-api/chat/completions`, {
      model: 'glm-4',
      messages: [
        {
          role: 'user',
          content: '如何创建社团？'
        }
      ]
    }, {
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${API_KEY}`
      },
      timeout: 30000
    });
    
    console.log('\n✅ 测试成功！');
    console.log('响应状态:', response.status);
    console.log('响应数据:', JSON.stringify(response.data, null, 2));
  } catch (error) {
    console.log('\n❌ 测试失败！');
    if (error.response) {
      console.log('响应状态:', error.response.status);
      console.log('响应数据:', JSON.stringify(error.response.data, null, 2));
    } else if (error.request) {
      console.log('请求已发送但没有收到响应');
      console.log('请求:', error.request);
    } else {
      console.log('请求配置错误:', error.message);
    }
    console.log('错误栈:', error.stack);
  }
}

// 运行测试
testRelativePath();
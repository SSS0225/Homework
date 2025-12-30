const axios = require('axios');

// 测试直接连接智谱AI API
async function testDirectApi() {
  console.log('正在测试直接连接智谱AI API...');
  try {
    const response = await axios.post('https://api.zhipuai.cn/v1/chat/completions', {
      model: 'glm-4',
      messages: [
        { role: 'system', content: '你是一个智能校园社团管理助手' },
        { role: 'user', content: '如何创建社团？' }
      ]
    }, {
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer 5bb2b7bf1d244892b419fab66f67232d.tqUAW3SoAUJzqtc7'
      },
      timeout: 30000
    });
    
    console.log('✅ 直接API连接成功！');
    console.log('响应数据:', response.data);
    return true;
  } catch (error) {
    console.log('❌ 直接API连接失败:', error.message);
    if (error.response) {
      console.log('响应状态:', error.response.status);
      console.log('响应数据:', error.response.data);
    }
    return false;
  }
}

// 测试通过本地代理连接
async function testProxyApi() {
  console.log('\n正在测试通过本地代理连接智谱AI API...');
  try {
    // 确保本地服务器已启动
    const response = await axios.post('http://localhost:3002/ai-api/chat/completions', {
      model: 'glm-4',
      messages: [
        { role: 'system', content: '你是一个智能校园社团管理助手' },
        { role: 'user', content: '如何创建社团？' }
      ]
    }, {
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer 5bb2b7bf1d244892b419fab66f67232d.tqUAW3SoAUJzqtc7'
      },
      timeout: 30000
    });
    
    console.log('✅ 代理API连接成功！');
    console.log('响应数据:', response.data);
    return true;
  } catch (error) {
    console.log('❌ 代理API连接失败:', error.message);
    if (error.response) {
      console.log('响应状态:', error.response.status);
      console.log('响应数据:', error.response.data);
    }
    return false;
  }
}

// 运行测试
async function runTests() {
  await testDirectApi();
  await testProxyApi();
}

runTests();
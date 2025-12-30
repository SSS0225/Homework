const axios = require('axios');

// 测试直接连接智谱AI API
async function testDirectApi() {
  console.log('测试直接连接智谱AI API...');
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
    
    console.log('直接API连接成功！');
    console.log('回答:', response.data.choices[0].message.content);
    return true;
  } catch (error) {
    console.log('直接API连接失败:', error.message);
    if (error.response) {
      console.log('状态码:', error.response.status);
      console.log('错误信息:', JSON.stringify(error.response.data, null, 2));
    }
    return false;
  }
}

testDirectApi();
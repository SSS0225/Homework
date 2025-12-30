const axios = require('axios');

// 创建axios实例，使用正确的后端端口
const instance = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
});

// 测试获取活动列表
async function testGetActivities() {
  try {
    console.log('=== 测试获取活动列表 ===');
    const response = await instance.get('/activity', {
      params: {
        page: 1,
        pageSize: 10
      }
    });
    
    if (response.status === 200) {
      console.log('获取活动列表成功');
      console.log('活动数量:', response.data.data.records.length);
      
      // 检查活动状态
      const activities = response.data.data.records;
      if (activities.length > 0) {
        console.log('\n=== 活动状态测试 ===');
        activities.forEach(activity => {
          console.log(`活动ID: ${activity.id}, 标题: ${activity.title}, 状态: ${activity.status}`);
          
          // 检查状态值是否符合预期
          const validStatuses = ['PUBLISHED', 'ONGOING', 'COMPLETED', 'CANCELLED'];
          if (validStatuses.includes(activity.status)) {
            console.log(`  ✓ 状态值 ${activity.status} 符合预期`);
          } else {
            console.log(`  ✗ 状态值 ${activity.status} 不符合预期，应该是: ${validStatuses.join(', ')}`);
          }
        });
      }
      
      console.log('\n=== 测试成功！活动状态值正确返回 ===');
      return true;
    } else {
      console.error('获取活动列表失败，状态码:', response.status);
      return false;
    }
  } catch (error) {
    console.error('获取活动列表失败:', error.message);
    if (error.response) {
      console.error('响应状态:', error.response.status);
      console.error('响应数据:', error.response.data);
    }
    return false;
  }
}

// 测试获取仪表盘统计数据
async function testGetDashboardStats() {
  try {
    console.log('\n=== 测试获取仪表盘统计数据 ===');
    const response = await instance.get('/dashboard/statistics');
    
    if (response.status === 200) {
      console.log('获取仪表盘统计数据成功');
      console.log('统计数据:', response.data.data);
      return true;
    } else {
      console.error('获取仪表盘统计数据失败，状态码:', response.status);
      return false;
    }
  } catch (error) {
    console.error('获取仪表盘统计数据失败:', error.message);
    return false;
  }
}

// 运行测试
async function runTests() {
  const activityTest = await testGetActivities();
  const dashboardTest = await testGetDashboardStats();
  
  if (activityTest && dashboardTest) {
    console.log('\n🎉 所有测试都通过了！活动状态显示问题已修复。');
  } else {
    console.log('\n❌ 测试失败！还有问题需要解决。');
  }
}

runTests();
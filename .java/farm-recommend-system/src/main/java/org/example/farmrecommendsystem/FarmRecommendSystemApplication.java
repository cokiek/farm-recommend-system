package org.example.farmrecommendsystem;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.example.farmrecommendsystem.entity.Crop;
import org.example.farmrecommendsystem.entity.FarmLand;
import org.example.farmrecommendsystem.entity.SysUser;
import org.example.farmrecommendsystem.mapper.CropMapper;
import org.example.farmrecommendsystem.mapper.FarmLandMapper;
import org.example.farmrecommendsystem.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class FarmRecommendSystemApplication implements CommandLineRunner {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private FarmLandMapper farmLandMapper;

    @Autowired
    private CropMapper cropMapper;

    public static void main(String[] args) {
        SpringApplication.run(FarmRecommendSystemApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        initUserData();
        initFarmLandData();
        initCropData();
    }

    private void initUserData() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        // 创建管理员用户
        createUserIfNotExist(encoder, "admin", "管理员", "13800138000", "ADMIN");
        createUserIfNotExist(encoder, "admin2", "副管理员", "13800138099", "ADMIN");

        // 创建30个农户用户
        String[] nicknames = {
            "张大山", "李秀英", "王铁柱", "赵春花", "刘建国",
            "陈美玲", "孙志强", "周桂兰", "吴德才", "郑秋菊",
            "钱国栋", "冯翠花", "杨永胜", "朱玉兰", "徐宝根",
            "何金凤", "高来福", "林桂香", "黄有财", "曹淑芬",
            "马占山", "谢丽娟", "韩文斌", "唐月红", "邓富贵",
            "萧碧云", "任长庚", "卢彩霞", "姚根生", "蒋小凤"
        };
        for (int i = 0; i < nicknames.length; i++) {
            String username = String.format("farmer%02d", i + 1);
            String phone = String.format("139000000%02d", i + 1);
            createUserIfNotExist(encoder, username, nicknames[i], phone, "FARMER");
        }
    }

    private void createUserIfNotExist(BCryptPasswordEncoder encoder, String username,
                                       String nickname, String phone, String role) {
        QueryWrapper<SysUser> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        SysUser existing = sysUserMapper.selectOne(wrapper);
        if (existing == null) {
            SysUser user = new SysUser();
            user.setUsername(username);
            user.setPassword(encoder.encode("123456"));
            user.setNickname(nickname);
            user.setPhone(phone);
            user.setRole(role);
            user.setStatus(1);
            sysUserMapper.insert(user);
        }
    }

    private void initFarmLandData() {
        int count = farmLandMapper.countAll();
        if (count == 0) {
            // ====== 真实数据：来源于耕地质量等级调查评价数据集（鄄城县66块耕地） ======
            // 土壤肥力(有机质g/kg)、pH、碱解氮、有效磷、速效钾均为实测数据
            // 降水量、日照、均温、无霜期为该地区气象站实测区间值

            // 聚类0: 中等肥力碱性型 (16块)
            FarmLand[] cluster0 = {
                createFarmLand("FL003", 19.50f, 8.26f, 588.7f, 2434.4f, 111.6f, 13.5f, 80.0f, "壤土", 13.0f, 201, 0),
                createFarmLand("FL006", 18.60f, 8.06f, 660.9f, 2351.3f, 139.6f, 11.0f, 154.0f, "壤土", 14.2f, 208, 0),
                createFarmLand("FL007", 16.00f, 8.25f, 614.0f, 2381.1f, 114.4f, 13.0f, 90.0f, "壤土", 14.4f, 205, 0),
                createFarmLand("FL008", 17.70f, 8.35f, 590.2f, 2426.0f, 103.0f, 27.5f, 96.0f, "砂壤土", 13.5f, 206, 0),
                createFarmLand("FL014", 15.80f, 8.33f, 607.8f, 2477.1f, 119.2f, 22.5f, 90.0f, "砂壤土", 13.5f, 206, 0),
                createFarmLand("FL016", 18.60f, 8.32f, 587.1f, 2477.0f, 121.8f, 20.2f, 165.0f, "壤土", 13.8f, 202, 0),
                createFarmLand("FL025", 17.60f, 8.27f, 629.4f, 2501.2f, 126.8f, 27.0f, 84.0f, "砂壤土", 14.3f, 199, 0),
                createFarmLand("FL039", 17.70f, 8.27f, 656.6f, 2375.7f, 130.3f, 15.5f, 148.0f, "壤土", 13.7f, 212, 0),
                createFarmLand("FL040", 16.40f, 8.13f, 596.5f, 2455.5f, 115.5f, 15.5f, 158.0f, "壤土", 13.9f, 201, 0),
                createFarmLand("FL041", 18.60f, 8.18f, 672.9f, 2501.1f, 116.5f, 19.0f, 67.0f, "砂壤土", 14.0f, 204, 0),
                createFarmLand("FL042", 17.90f, 7.94f, 619.9f, 2484.3f, 96.4f, 18.5f, 94.0f, "壤土", 13.6f, 211, 0),
                createFarmLand("FL044", 17.20f, 8.18f, 638.8f, 2396.0f, 107.7f, 24.0f, 77.0f, "壤土", 13.3f, 197, 0),
                createFarmLand("FL048", 18.20f, 8.17f, 637.6f, 2398.6f, 131.1f, 23.0f, 131.0f, "粘土", 13.7f, 208, 0),
                createFarmLand("FL050", 19.10f, 8.29f, 621.1f, 2522.8f, 131.4f, 16.0f, 97.0f, "壤土", 13.1f, 215, 0),
                createFarmLand("FL051", 17.80f, 8.24f, 678.4f, 2369.7f, 124.6f, 11.8f, 142.0f, "壤土", 13.6f, 205, 0),
                createFarmLand("FL064", 18.60f, 8.09f, 586.9f, 2363.6f, 97.4f, 10.5f, 87.0f, "砂壤土", 14.3f, 207, 0),
            };

            // 聚类1: 高肥力高钾型 (15块)
            FarmLand[] cluster1 = {
                createFarmLand("FL011", 22.80f, 7.92f, 662.9f, 2473.7f, 141.6f, 38.0f, 236.0f, "壤土", 14.3f, 213, 1),
                createFarmLand("FL012", 21.80f, 7.97f, 599.2f, 2363.9f, 138.7f, 17.0f, 266.0f, "粘土", 14.0f, 204, 1),
                createFarmLand("FL013", 21.20f, 7.77f, 678.5f, 2521.1f, 117.8f, 29.0f, 196.0f, "壤土", 14.3f, 207, 1),
                createFarmLand("FL022", 22.50f, 8.29f, 625.9f, 2403.0f, 128.3f, 26.0f, 232.0f, "壤土", 13.4f, 212, 1),
                createFarmLand("FL026", 20.30f, 7.99f, 642.7f, 2508.4f, 135.0f, 28.0f, 219.0f, "壤土", 13.6f, 197, 1),
                createFarmLand("FL034", 19.10f, 8.00f, 617.4f, 2382.3f, 127.7f, 22.0f, 248.0f, "粘土", 14.4f, 211, 1),
                createFarmLand("FL038", 19.50f, 8.11f, 588.6f, 2447.2f, 127.7f, 33.0f, 220.0f, "壤土", 13.1f, 212, 1),
                createFarmLand("FL043", 21.60f, 8.31f, 625.1f, 2399.6f, 115.8f, 26.0f, 260.0f, "粘土", 13.1f, 195, 1),
                createFarmLand("FL052", 18.20f, 8.32f, 660.1f, 2371.9f, 128.9f, 9.5f, 236.0f, "壤土", 13.3f, 212, 1),
                createFarmLand("FL054", 22.50f, 8.06f, 667.4f, 2365.1f, 134.8f, 27.0f, 262.0f, "壤土", 14.2f, 212, 1),
                createFarmLand("FL055", 20.40f, 7.67f, 589.8f, 2480.4f, 125.3f, 26.0f, 215.0f, "壤土", 13.8f, 195, 1),
                createFarmLand("FL056", 20.80f, 7.92f, 676.9f, 2535.3f, 131.5f, 26.0f, 188.0f, "砂壤土", 14.3f, 200, 1),
                createFarmLand("FL061", 21.30f, 8.25f, 676.9f, 2465.8f, 114.8f, 34.0f, 229.0f, "砂壤土", 13.8f, 205, 1),
                createFarmLand("FL063", 21.90f, 8.28f, 595.7f, 2542.2f, 127.2f, 27.0f, 242.0f, "壤土", 13.1f, 200, 1),
                createFarmLand("FL065", 19.60f, 8.11f, 592.0f, 2528.1f, 125.6f, 12.0f, 225.0f, "壤土", 13.4f, 214, 1),
            };

            // 聚类2: 低肥力低氮型 (16块)
            FarmLand[] cluster2 = {
                createFarmLand("FL001", 18.50f, 8.27f, 643.9f, 2355.0f, 90.7f, 13.5f, 185.0f, "壤土", 13.4f, 202, 2),
                createFarmLand("FL002", 13.80f, 7.93f, 594.0f, 2370.5f, 82.2f, 22.5f, 80.0f, "壤土", 14.1f, 212, 2),
                createFarmLand("FL004", 12.30f, 8.13f, 603.3f, 2470.4f, 73.7f, 12.5f, 114.0f, "壤土", 13.8f, 215, 2),
                createFarmLand("FL010", 12.00f, 7.92f, 592.5f, 2534.5f, 95.6f, 13.2f, 186.0f, "壤土", 13.1f, 204, 2),
                createFarmLand("FL018", 14.60f, 8.05f, 648.8f, 2393.9f, 84.9f, 17.0f, 121.0f, "壤土", 13.5f, 196, 2),
                createFarmLand("FL020", 16.20f, 8.39f, 586.6f, 2532.6f, 93.5f, 18.5f, 225.0f, "壤土", 13.9f, 205, 2),
                createFarmLand("FL023", 16.80f, 8.06f, 633.9f, 2499.4f, 93.4f, 16.0f, 186.0f, "粘土", 13.6f, 213, 2),
                createFarmLand("FL027", 16.50f, 8.24f, 618.5f, 2469.2f, 103.5f, 29.0f, 140.0f, "壤土", 13.7f, 203, 2),
                createFarmLand("FL029", 16.80f, 8.13f, 648.2f, 2457.4f, 102.7f, 15.0f, 151.0f, "壤土", 13.4f, 215, 2),
                createFarmLand("FL033", 13.10f, 8.15f, 609.8f, 2477.8f, 53.8f, 23.0f, 198.0f, "壤土", 13.9f, 199, 2),
                createFarmLand("FL036", 15.90f, 8.27f, 672.9f, 2525.7f, 84.4f, 26.0f, 128.0f, "壤土", 14.2f, 204, 2),
                createFarmLand("FL047", 18.20f, 7.93f, 601.4f, 2376.5f, 83.6f, 25.0f, 107.0f, "壤土", 14.4f, 213, 2),
                createFarmLand("FL049", 14.30f, 8.38f, 599.0f, 2369.4f, 90.7f, 23.0f, 100.0f, "砂壤土", 13.6f, 208, 2),
                createFarmLand("FL053", 15.30f, 8.21f, 624.9f, 2434.4f, 90.7f, 13.0f, 97.0f, "砂壤土", 13.4f, 202, 2),
                createFarmLand("FL057", 13.70f, 8.12f, 620.6f, 2446.3f, 93.9f, 11.5f, 121.0f, "砂壤土", 14.3f, 196, 2),
                createFarmLand("FL058", 14.50f, 8.34f, 596.5f, 2350.4f, 92.8f, 14.0f, 72.0f, "壤土", 13.6f, 209, 2),
            };

            // 聚类3: 良好肥力均衡型 (19块)
            FarmLand[] cluster3 = {
                createFarmLand("FL005", 19.20f, 7.76f, 650.1f, 2433.9f, 114.9f, 38.0f, 92.0f, "砂壤土", 13.7f, 203, 3),
                createFarmLand("FL009", 17.70f, 8.11f, 640.4f, 2511.4f, 122.8f, 28.5f, 156.0f, "砂壤土", 14.1f, 212, 3),
                createFarmLand("FL015", 18.40f, 8.11f, 615.5f, 2484.0f, 115.2f, 26.5f, 97.0f, "壤土", 14.1f, 215, 3),
                createFarmLand("FL017", 18.70f, 7.98f, 596.3f, 2425.9f, 141.7f, 30.0f, 144.0f, "壤土", 14.5f, 215, 3),
                createFarmLand("FL019", 19.80f, 8.11f, 602.9f, 2356.4f, 123.4f, 27.5f, 173.0f, "壤土", 13.5f, 203, 3),
                createFarmLand("FL021", 18.40f, 7.66f, 601.3f, 2449.8f, 126.9f, 28.0f, 80.0f, "砂壤土", 14.3f, 215, 3),
                createFarmLand("FL024", 18.90f, 7.93f, 619.9f, 2393.9f, 125.8f, 22.0f, 134.0f, "砂壤土", 14.5f, 211, 3),
                createFarmLand("FL028", 20.80f, 8.03f, 677.1f, 2522.2f, 137.4f, 36.0f, 134.0f, "砂壤土", 13.0f, 198, 3),
                createFarmLand("FL030", 21.20f, 8.07f, 614.0f, 2408.7f, 134.9f, 35.0f, 151.0f, "壤土", 13.2f, 195, 3),
                createFarmLand("FL031", 18.60f, 8.29f, 675.4f, 2525.2f, 118.6f, 30.0f, 148.0f, "壤土", 13.4f, 211, 3),
                createFarmLand("FL032", 19.20f, 7.74f, 656.2f, 2451.5f, 128.4f, 33.0f, 74.0f, "砂壤土", 13.2f, 215, 3),
                createFarmLand("FL035", 20.00f, 7.83f, 671.8f, 2469.8f, 135.7f, 21.0f, 134.0f, "粘土", 13.7f, 198, 3),
                createFarmLand("FL037", 17.60f, 8.04f, 603.9f, 2398.2f, 119.4f, 35.0f, 158.0f, "壤土", 13.9f, 197, 3),
                createFarmLand("FL045", 20.30f, 8.26f, 650.8f, 2361.8f, 141.7f, 30.0f, 154.0f, "壤土", 13.1f, 196, 3),
                createFarmLand("FL046", 19.80f, 8.10f, 666.0f, 2364.2f, 114.8f, 30.0f, 154.0f, "壤土", 13.4f, 210, 3),
                createFarmLand("FL059", 17.10f, 8.22f, 608.5f, 2489.3f, 113.3f, 31.0f, 111.0f, "壤土", 14.1f, 212, 3),
                createFarmLand("FL060", 20.90f, 8.11f, 646.2f, 2447.3f, 123.5f, 34.0f, 104.0f, "壤土", 13.3f, 201, 3),
                createFarmLand("FL062", 21.10f, 7.71f, 585.7f, 2466.8f, 118.7f, 30.0f, 107.0f, "壤土", 13.8f, 211, 3),
                createFarmLand("FL066", 19.60f, 7.97f, 584.0f, 2366.4f, 133.9f, 23.0f, 104.0f, "壤土", 14.0f, 213, 3),
            };

            // 插入所有耕地数据（66块，来源于真实调查评价数据）
            FarmLand[][] allClusters = {cluster0, cluster1, cluster2, cluster3};
            for (FarmLand[] cluster : allClusters) {
                for (FarmLand farmLand : cluster) {
                    farmLandMapper.addFarmLand(farmLand);
                    farmLandMapper.updateClusterLabel(farmLand.getLandCode(), farmLand.getClusterLabel());
                }
            }
            System.out.println("耕地数据初始化完成！(66条记录, 4个聚类, 数据来源: 耕地质量等级调查评价数据集)");
        }
    }

    private void initCropData() {
        int count = cropMapper.countAll();
        if (count == 0) {
            // ====== 真实数据：作物参数来源于Crop_recommendation数据集和data_core肥料数据集 ======
            // 种植建议中的N/P/K需求量、温度、pH等参数均为数据集统计均值
            Crop[] crops = new Crop[]{
                // 聚类0适配: 中等肥力碱性型 — 适合耐碱、中等养分需求作物
                createCrop("小麦", 0, 1200f,
                    "数据集分析: 适宜N=40mg/kg, P=68mg/kg, K=80mg/kg, pH 7.3, 温度19℃。推荐施用尿素(Urea)。冬前镇压保墒，春季追施返青肥，注意锈病和蚜虫防治"),
                createCrop("鹰嘴豆", 0, 1100f,
                    "数据集分析: 适宜N=40mg/kg, P=68mg/kg, K=80mg/kg, pH 7.3, 温度19℃。属豆科固氮作物，适合偏碱土壤轮作，注意枯萎病防治"),
                createCrop("扁豆", 0, 950f,
                    "数据集分析: 适宜N=19mg/kg, P=68mg/kg, K=19mg/kg, pH 6.9, 温度25℃。耐碱性强，短生育期，建议与禾本科作物轮作"),
                createCrop("橙子", 0, 3500f,
                    "数据集分析: 适宜N=20mg/kg, P=17mg/kg, K=10mg/kg, pH 7.0, 降水111mm。经济效益高，建议深翻改土、增施有机肥"),
                createCrop("石榴", 0, 4200f,
                    "数据集分析: 适宜N=19mg/kg, P=19mg/kg, K=40mg/kg, pH 6.4, 温度22℃。耐旱耐碱，建议疏花疏果提高品质"),
                createCrop("黑豆", 0, 1050f,
                    "数据集分析: 适宜N=40mg/kg, P=68mg/kg, K=19mg/kg, pH 7.1, 温度30℃。耐碱固氮作物，建议合理密植"),

                // 聚类1适配: 高肥力高钾型 — 适合高养分需求作物
                createCrop("水稻", 1, 1500f,
                    "数据集分析: 适宜N=80mg/kg, P=48mg/kg, K=40mg/kg, pH 6.4, 降水236mm。需充足水分，建议施用尿素(Urea)，注意稻瘟病防治"),
                createCrop("玉米", 1, 1800f,
                    "数据集分析: 适宜N=78mg/kg, P=48mg/kg, K=20mg/kg, pH 6.3, 温度22℃。推荐施用尿素(Urea)。合理密植，注意玉米螟防治"),
                createCrop("棉花", 1, 2200f,
                    "数据集分析: 适宜N=118mg/kg, P=46mg/kg, K=20mg/kg, pH 6.9, 温度24℃。推荐14-35-14复合肥。适时打顶，注意棉铃虫防治"),
                createCrop("黄麻", 1, 1600f,
                    "数据集分析: 适宜N=78mg/kg, P=47mg/kg, K=40mg/kg, pH 6.7, 降水175mm。纤维作物，需高肥力土壤，建议深翻种植"),
                createCrop("咖啡", 1, 5500f,
                    "数据集分析: 适宜N=101mg/kg, P=29mg/kg, K=30mg/kg, pH 6.8, 降水158mm。经济价值高，建议遮阴栽培、合理修剪"),
                createCrop("香蕉", 1, 3800f,
                    "数据集分析: 适宜N=100mg/kg, P=82mg/kg, K=50mg/kg, pH 6.0, 温度27℃。需高肥高钾土壤，建议施用DAP磷酸二铵"),

                // 聚类2适配: 低肥力低氮型 — 适合耐贫瘠、低养分需求作物
                createCrop("绿豆", 2, 1300f,
                    "数据集分析: 适宜N=21mg/kg, P=47mg/kg, K=20mg/kg, pH 6.7, 温度29℃。耐瘠薄固氮作物，短生育期，建议与主粮轮作"),
                createCrop("蛾豆", 2, 1000f,
                    "数据集分析: 适宜N=21mg/kg, P=48mg/kg, K=20mg/kg, pH 6.8, 温度28℃。耐旱耐瘠薄豆科作物，适合间套作"),
                createCrop("木豆", 2, 1150f,
                    "数据集分析: 适宜N=21mg/kg, P=68mg/kg, K=20mg/kg, pH 5.8, 降水150mm。多年生豆科灌木，耐贫瘠，固氮改土"),
                createCrop("芸豆", 2, 1400f,
                    "数据集分析: 适宜N=21mg/kg, P=68mg/kg, K=20mg/kg, pH 5.8, 温度20℃。喜凉豆科作物，低氮需求，建议搭架种植"),
                createCrop("椰子", 2, 4800f,
                    "数据集分析: 适宜N=22mg/kg, P=17mg/kg, K=31mg/kg, pH 6.0, 降水176mm。低氮需求热带作物，经济价值高"),
                createCrop("苹果", 2, 5200f,
                    "数据集分析: 适宜N=21mg/kg, P=134mg/kg, K=200mg/kg, pH 5.9, 温度23℃。经济效益高，建议矮化密植，合理修剪"),

                // 聚类3适配: 良好肥力均衡型 — 适合对土壤要求适中的高效作物
                createCrop("西瓜", 3, 2800f,
                    "数据集分析: 适宜N=99mg/kg, P=17mg/kg, K=50mg/kg, pH 6.5, 温度26℃。推荐20-20复合肥。嫁接栽培抗枯萎病"),
                createCrop("甜瓜", 3, 3200f,
                    "数据集分析: 适宜N=100mg/kg, P=18mg/kg, K=50mg/kg, pH 6.4, 温度29℃。建议吊蔓栽培，注意白粉病防治"),
                createCrop("木瓜", 3, 3600f,
                    "数据集分析: 适宜N=50mg/kg, P=59mg/kg, K=50mg/kg, pH 6.7, 温度34℃。热带水果，建议大棚栽培延长产期"),
                createCrop("葡萄", 3, 6000f,
                    "数据集分析: 适宜N=23mg/kg, P=133mg/kg, K=200mg/kg, pH 6.0, 温度24℃。高经济效益，建议架式栽培、合理疏果"),
                createCrop("芒果", 3, 4500f,
                    "数据集分析: 适宜N=20mg/kg, P=27mg/kg, K=30mg/kg, pH 5.8, 温度31℃。热带水果，建议冬季控水促花"),
                createCrop("花生", 3, 1600f,
                    "数据集分析: 适宜N=22mg/kg, P=17mg/kg, K=31mg/kg, 温度27℃。推荐施用DAP磷酸二铵。起垄种植，排水良好"),
            };

            for (Crop crop : crops) {
                cropMapper.addCrop(crop);
            }
            System.out.println("作物数据初始化完成！(24种作物, 4个聚类, 数据来源: Crop_recommendation & data_core数据集)");
        }
    }

    private FarmLand createFarmLand(String landCode, float soilFertility, float soilPh,
                                     float rainfall, float sunshine,
                                     float nitrogen, float phosphorus, float potassium,
                                     String soilTexture, float avgTemperature, int frostFreePeriod,
                                     Integer clusterLabel) {
        FarmLand farmLand = new FarmLand();
        farmLand.setLandCode(landCode);
        farmLand.setSoilFertility(soilFertility);
        farmLand.setSoilPh(soilPh);
        farmLand.setRainfall(rainfall);
        farmLand.setSunshine(sunshine);
        farmLand.setNitrogen(nitrogen);
        farmLand.setPhosphorus(phosphorus);
        farmLand.setPotassium(potassium);
        farmLand.setSoilTexture(soilTexture);
        farmLand.setAvgTemperature(avgTemperature);
        farmLand.setFrostFreePeriod(frostFreePeriod);
        farmLand.setClusterLabel(clusterLabel);
        return farmLand;
    }

    private Crop createCrop(String cropName, int adaptClusterLabel, float economicBenefit, String plantingSuggestion) {
        Crop crop = new Crop();
        crop.setCropName(cropName);
        crop.setAdaptClusterLabel(adaptClusterLabel);
        crop.setEconomicBenefit(economicBenefit);
        crop.setPlantingSuggestion(plantingSuggestion);
        return crop;
    }
}

USE animaladopt;

-- 插入用户数据
INSERT INTO `user_account` (`id`,`username`, `password`, `email`, `phone`, `address`, `occupation`, `experience`, `profile_pic`)
VALUES
    (1,'admin', '123456', 'admin@example.com', '1234567890', '测试市测试街123号', '工程师', '有5年猫狗饲养经验', NULL),
    (2,'john_doe', 'password123', 'john@example.com', '1234567891', '斯普林菲尔德橡树大道456号', '教师', '有小型动物饲养经验', NULL),
    (3,'sarah_smith', 'password123', 'sarah@example.com', '1234567892', '河滨市枫叶路789号', '兽医', '具备专业动物护理经验', NULL),
    (4,'mike_wilson', 'password123', 'mike@example.com', '1234567893', '湖畔市松树街321号', '软件开发工程师', '首次养宠物', NULL);

-- 插入卖家数据
INSERT INTO `seller` (`id`, `name`, `contact_info`, `location`, `login_name`, `password`)
VALUES
    (1, '快乐宠物店', 'seller@example.com | 555-0001', '市中心宠物街123号', 'happy_pet_store', '123456'),
    (2, '爱欣爪印救助站', 'rescue@lovingpaws.com | 555-0002', '上城区救助路456号', 'loving_paws_rescue', '123456'),
    (3, '家庭宠物中心', 'info@familypet.com | 555-0003', '郊区家庭大道789号', 'family_pet_center', '123456'),
    (4, 'Animal Haven', 'contact@animalhaven.org | 555-0004', '市中心庇护街321号', 'animal_haven', '123456');

-- 插入宠物类型
INSERT INTO `pet_type` (`id`,`name`)
VALUES
    (1,'Dog'),
    (2,'Cat'),
    (3,'Bird'),
    (4,'Small Mammal');

-- 插入宠物数据 (狗)
INSERT INTO `pet` (`name`, `type_id`, `age`, `gender`, `breed`, `health_status`, `personality_description`, `adoption_requirements`, `adopted_status`, `seller_id`)
VALUES
    ('Buddy', 1, 3, 'M', 'Labrador', '身体健康，已绝育，疫苗接种齐全', '性格友好且精力充沛，喜欢捡球和游泳', '需要每日运动，优先有围栏庭院，适合有孩子的家庭', 0, 1),
    ('Max', 1, 1, 'M', 'Golden Retriever', '身体状况优秀，已接种疫苗并植入芯片', '活泼亲人，对孩子非常温柔', '适合活跃型家庭，需要规律散步和玩耍', 0, 2),
    ('Luna', 1, 5, 'F', 'German Shepherd', '身体健康，已绝育，后腿有轻微关节炎', '忠诚稳重，训练良好，性格安静', '优先有养犬经验者，家庭环境安静，不建议有幼童', 0, 1),
    ('Charlie', 1, 2, 'M', 'Beagle', '身体健康，已绝育，疫苗齐全', '好奇心强，性格友善，喜欢探索', '需要安全围栏，对训练有耐心的主人', 0, 3),
    ('Bella', 1, 4, 'F', 'Border Collie', '身体状况优秀，已绝育，精力旺盛', '非常聪明，需要大量智力刺激', '需要高强度运动，建议有牧羊犬经验者', 0, 2);

-- 插入宠物数据 (猫)
INSERT INTO `pet` (`name`, `type_id`, `age`, `gender`, `breed`, `health_status`, `personality_description`, `adoption_requirements`, `adopted_status`, `seller_id`)
VALUES
    ('Whiskers', 2, 2, 'F', 'Persian', '身体健康，已绝育，需要定期梳毛', '性格温顺黏人，喜欢被抚摸', '仅限室内饲养，需要每日梳理毛发', 0, 1),
    ('Mittens', 2, 3, 'F', 'Siamese', '健康状况良好，已绝育，活跃且爱叫', '社交性强，非常依赖人', '需要互动频繁的主人，仅限室内饲养', 0, 4),
    ('Oliver', 2, 1, 'M', 'British Shorthair', '身体健康，已绝育，活泼的小猫', '精力充沛，喜欢玩具和攀爬', '需做好防护措施，准备玩具和猫抓板', 0, 3),
    ('Shadow', 2, 6, 'M', 'Domestic Shorthair', '老年猫，已绝育，有轻度肾脏问题，通过饮食控制', '性格温和安静，喜欢安稳环境', '适合安静家庭，有老年猫护理经验更佳', 0, 4),
    ('Ginger', 2, 2, 'F', 'Maine Coon', '身体健康，已绝育，体型较大', '性格友好，能与其他宠物相处', '需要较大活动空间及定期梳毛', 0, 2);

-- 插入宠物数据 (鸟类)
INSERT INTO `pet` (`name`, `type_id`, `age`, `gender`, `breed`, `health_status`, `personality_description`, `adoption_requirements`, `adopted_status`, `seller_id`)
VALUES
    ('Tweety', 3, 2, 'U', 'Canary', '身体健康，歌声优美', '性格温顺，清晨会唱歌', '需要安静环境，合适的鸟笼和饮食', 0, 3),
    ('Polly', 3, 5, 'F', 'African Grey Parrot', '身体健康，非常聪明', '爱说话，学习能力强', '需有养鸟经验者，并有充足互动时间', 0, 4),
    ('Kiwi', 3, 1, 'M', 'Budgie', '年轻健康，活跃好动', '活泼爱叫，社交性强', '合适的鸟笼尺寸，每日互动', 0, 3);

-- 插入宠物数据 (小型哺乳动物)
INSERT INTO `pet` (`name`, `type_id`, `age`, `gender`, `breed`, `health_status`, `personality_description`, `adoption_requirements`, `adopted_status`, `seller_id`)
VALUES
    ('Nibbles', 4, 1, 'M', 'Rabbit', '身体健康，已绝育，已训练如厕', '性格温顺友好，喜欢吃蔬菜', '室内饲养，需要防啃咬空间、干草和蔬菜', 0, 2),
    ('Squeaky', 4, 0, 'F', 'Guinea Pig', '幼年健康，群居型动物', '性格温顺爱叫，喜欢陪伴', '建议成对领养，合适笼舍和饮食', 0, 3),
    ('Whisker', 4, 1, 'M', 'Hamster', '身体健康，夜间活跃', '独立可爱，喜欢跑轮', '合适的仓鼠饲养环境，白天需安静', 0, 4);

-- 插入宠物图片 (狗)
INSERT INTO `pet_image` (`pet_id`, `url`, `caption`, `is_primary`)
VALUES
    (1, 'https://images.unsplash.com/photo-1587300003388-59208cc962cb?w=400', 'Buddy在公园玩耍', 1),
    (1, 'https://images.unsplash.com/photo-1552053831-71594a27632d?w=400', 'Buddy肖像', 0),
    (2, 'https://images.unsplash.com/photo-1633722715463-d30f4f325e24?w=400', 'Max开心的表情', 1),
    (2, 'https://images.unsplash.com/photo-1612536908291-0de8ecf6e5cf?w=400', 'Max玩接球游戏', 0),
    (3, 'https://images.unsplash.com/photo-1568572933382-74d440642117?w=400', 'Luna坐姿优美', 1),
    (4, 'https://images.unsplash.com/photo-1505628346881-b72b27e84530?w=400', 'Charlie探索环境', 1),
    (5, 'https://images.unsplash.com/photo-1587402092301-725e37c70fd8?w=400', 'Bella放牧', 1);

-- 插入宠物图片 (猫)
INSERT INTO `pet_image` (`pet_id`, `url`, `caption`, `is_primary`)
VALUES
    (6, 'https://images.unsplash.com/photo-1574158622682-e40e69881006?w=400', 'Whiskers放松', 1),
    (6, 'https://images.unsplash.com/photo-1573865526739-10c1d3a1f0cc?w=400', 'Whiskers肖像', 0),
    (7, 'https://images.unsplash.com/photo-1513360371669-4adf3dd7dff8?w=400', 'Mittens威严的外观', 1),
    (8, 'https://images.unsplash.com/photo-1606214174585-fe31582dc6ee?w=400', 'Oliver玩耍', 1),
    (9, 'https://images.unsplash.com/photo-1519052537078-e6302a4968d4?w=400', 'Shadow休息', 1),
    (10, '/uploads/images/tabby-maine-coon.jpg', 'Ginger威严', 1);

-- 插入宠物图片 (鸟类)
INSERT INTO `pet_image` (`pet_id`, `url`, `caption`, `is_primary`)
VALUES
    (11, 'https://images.unsplash.com/photo-1552728089-57bdde30beb3?w=400', 'Tweety唱歌', 1),
    (12, '/uploads/images/polly.webp', 'Polly说话', 1),
    (13, '/uploads/images/budgie.jpg', 'Kiwi在栖木上', 1);

-- 插入宠物图片 (小型哺乳动物)
INSERT INTO `pet_image` (`pet_id`, `url`, `caption`, `is_primary`)
VALUES
    (14, 'https://images.unsplash.com/photo-1585110396000-c9ffd4e4b308?w=400', 'Nibbles进食', 1),
    (15, '/uploads/images/pig.webp', 'Squeaky肖像', 1),
    (16, 'https://images.unsplash.com/photo-1425082661705-1834bfd09dca?w=400', 'Whisker在栖息地', 1);

-- 插入疫苗记录
INSERT INTO `vaccination_record` (`pet_id`, `vaccine_name`, `date_administered`, `notes`)
VALUES
    (1, 'Rabies', '2024-06-01', '下次接种时间 2025-06-01'),
    (1, 'DHPP', '2024-06-01', '犬瘟热、肝炎、细小病毒、副流感'),
    (2, 'Rabies', '2024-07-01', '下次接种时间 2025-07-01'),
    (2, 'DHPP', '2024-07-01', '核心疫苗已接种'),
    (3, 'Rabies', '2023-05-15', '需要更新'),
    (3, 'DHPP', '2024-05-15', '近期加强针'),
    (4, 'Rabies', '2024-08-10', '当前有效'),
    (5, 'Rabies', '2024-04-20', '下次接种时间 2025-04-20'),
    (6, 'FVRCP', '2024-05-15', '猫疱疹病毒、猫杯状病毒、猫泛白细胞减少症'),
    (6, 'Rabies', '2024-05-15', '已接种'),
    (7, 'FVRCP', '2024-03-20', '核心疫苗已接种'),
    (8, 'FVRCP', '2024-09-01', '幼猫系列完成'),
    (9, 'FVRCP', '2023-06-10', '老年猫，维持接种计划'),
    (10, 'FVRCP', '2024-06-15', '所有疫苗接种齐全');

-- 插入领养申请
INSERT INTO `adoption_request` (`request_number`, `user_id`, `pet_id`, `address`, `occupation`, `experience`, `status`)
VALUES
    ('REQ-0001', 1, 1, '测试市测试街123号', '工程师', '有5年猫狗饲养经验', 'PENDING'),
    ('REQ-0002', 2, 6, '斯普林菲尔德橡树大道456号', '教师', '有猫饲养经验，之前养过波斯猫', 'APPROVED'),
    ('REQ-0003', 3, 3, '河滨市枫叶路789号', '兽医', '有所有品种的专业经验', 'APPROVED'),
    ('REQ-0004', 4, 8, '湖畔市松树街321号', '软件开发工程师', '首次养猫，已做充分研究', 'PENDING');

-- 插入领养环境照片
INSERT INTO `adoption_env_photos` (`request_id`, `url`, `description`)
VALUES
    (1, 'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400', '带宠物区域的客厅'),
    (1, 'https://images.unsplash.com/photo-1556912173-46c336c7fd55?w=400', '带围栏的后院'),
    (2, 'https://images.unsplash.com/photo-1556911220-bff31c812dba?w=400', '舒适的室内空间'),
    (3, 'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400', '宽敞的居住区域'),
    (4, 'https://images.unsplash.com/photo-1556912167-f556f1f39faa?w=400', '适合猫咪的公寓');

-- 插入消息通知
INSERT INTO `message` (`user_id`, `message_type`, `message_content`, `is_read`)
VALUES
    (1, 'NOTIFICATION', '您的领养申请 REQ-0001 为Buddy已收到并正在审核中。', 0),
    (2, 'NOTIFICATION', '恭喜！您的领养申请 REQ-0002 为Whiskers已通过审核。', 1),
    (3, 'NOTIFICATION', '好消息！您的领养申请 REQ-0003 为Luna已通过审核。', 1),
    (4, 'NOTIFICATION', '您的领养申请 REQ-0004 为Oliver正在审核中。', 0),
    (1, 'SYSTEM', '欢迎来到宠物领养平台！浏览可领养宠物并提交申请。', 1),
    (2, 'NOTIFICATION', '请尽快安排与Whiskers的见面。', 0);

-- 插入评价
INSERT INTO `evaluation` (`user_id`, `pet_id`, `health_rating`, `process_rating`, `service_rating`, `comment`)
VALUES
    (1, 6, 5, 5, 5, 'Whiskers真是太棒了！领养流程顺畅，工作人员非常有帮助。强烈推荐！'),
    (3, 3, 5, 4, 5, 'Luna非常适合我们的家庭。她训练有素，性格温顺。流程比预期时间稍长，但很值得。');

-- 插入评价图片
INSERT INTO `evaluation_images` (`evaluation_id`, `url`)
VALUES
    (1, 'https://images.unsplash.com/photo-1574158622682-e40e69881006?w=400'),
    (1, 'https://images.unsplash.com/photo-1573865526739-10c1d3a1f0cc?w=400'),
    (2, 'https://images.unsplash.com/photo-1568572933382-74d440642117?w=400');

-- 插入对话
INSERT INTO `conversation` (`user_id`, `seller_id`, `is_unread`)
VALUES
    (1, 1, 1),
    (2, 1, 0),
    (3, 1, 0),
    (4, 3, 1);

-- 插入对话消息
INSERT INTO `conversation_message` (`conversation_id`, `sender_type`, `sender_id`, `message_content`)
VALUES
    (1, 'USER', 1, '您好，我对Buddy很感兴趣。他还可领养吗？'),
    (1, 'SELLER', 1, '是的，Buddy仍然可领养！他是一只很棒的狗。您想安排一次见面吗？'),
    (1, 'USER', 1, '那太好了！这周有哪些时间可以安排？'),
    (2, 'USER', 2, '您好，我想了解更多关于Whiskers梳理需求的信息。'),
    (2, 'SELLER', 1, '由于Whiskers有长毛波斯猫的毛发，需要每天梳理。我们可以在领养时提供梳理建议。'),
    (2, 'USER', 2, '完美！我有养波斯猫的经验。我会提交一份申请。'),
    (3, 'USER', 3, 'Luna和其他狗相处得好吗？我家里有一只小梗犬。'),
    (3, 'SELLER', 1, 'Luna已经和其他狗社会化了，通常表现良好。我们建议进行有监督的介绍。'),
    (4, 'USER', 4, 'Oliver喜欢什么类型的玩具？'),
    (4, 'SELLER', 3, 'Oliver喜欢羽毛棒和激光笔！他非常活泼好动。');


-- Insert seller images
INSERT INTO `seller_image` (`seller_id`, `url`, `image_type`)
VALUES
    (1, '/uploads/images/happy_house.webp', 'PROFILE'),
    (2, '/uploads/images/pawn.webp', 'PROFILE'),
    (3, '/uploads/images/family_house.webp', 'PROFILE'),
    (4, '/uploads/images/animal_haven.webp', 'PROFILE');

-- Query validation
SELECT 'Data insertion completed successfully!' AS status;

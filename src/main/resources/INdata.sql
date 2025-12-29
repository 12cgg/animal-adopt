USE animaladopt;

-- 插入用户数据
INSERT INTO `user_account` (`username`, `password`, `email`, `phone`, `address`, `occupation`, `experience`, `profile_pic`)
VALUES
    ('admin', '123456', 'admin@example.com', '1234567890', '123 Test St, Test City', 'Engineer', 'Has kept cats and dogs for 5 years', NULL),
    ('john_doe', 'password123', 'john@example.com', '1234567891', '456 Oak Ave, Springfield', 'Teacher', 'Experienced with small animals', NULL),
    ('sarah_smith', 'password123', 'sarah@example.com', '1234567892', '789 Maple Dr, Riverside', 'Veterinarian', 'Professional animal care experience', NULL),
    ('mike_wilson', 'password123', 'mike@example.com', '1234567893', '321 Pine St, Lakeside', 'Software Developer', 'First time pet owner', NULL);

-- 插入卖家数据
INSERT INTO `seller` (`name`, `contact_info`, `location`)
VALUES
    ('Happy Pets Seller', 'seller@example.com | 555-0001', '123 Pet Lane, Downtown'),
    ('Loving Paws Rescue', 'rescue@lovingpaws.com | 555-0002', '456 Rescue Road, Uptown'),
    ('Family Pet Center', 'info@familypet.com | 555-0003', '789 Family Ave, Suburb'),
    ('Animal Haven', 'contact@animalhaven.org | 555-0004', '321 Haven Street, City Center');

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
    ('Buddy', 1, 3, 'M', 'Labrador', 'Good health, neutered, up-to-date on vaccinations', 'Friendly and energetic, loves to play fetch and swim', 'Requires daily exercise, fenced yard preferred, good with children', 0, 1),
    ('Max', 1, 1, 'M', 'Golden Retriever', 'Excellent health, vaccinated, microchipped', 'Playful and loving, very gentle with kids', 'Active family preferred, needs regular walks and playtime', 0, 2),
    ('Luna', 1, 5, 'F', 'German Shepherd', 'Good health, spayed, some arthritis in hind legs', 'Loyal and protective, well-trained, calm demeanor', 'Experienced dog owner preferred, quiet home, no small children', 0, 1),
    ('Charlie', 1, 2, 'M', 'Beagle', 'Healthy, neutered, all vaccinations current', 'Curious and friendly, loves to sniff and explore', 'Secure yard required, patient owner for training', 0, 3),
    ('Bella', 1, 4, 'F', 'Border Collie', 'Excellent health, spayed, high energy', 'Very intelligent, needs mental stimulation', 'Active lifestyle required, experience with herding breeds preferred', 0, 2);

-- 插入宠物数据 (猫)
INSERT INTO `pet` (`name`, `type_id`, `age`, `gender`, `breed`, `health_status`, `personality_description`, `adoption_requirements`, `adopted_status`, `seller_id`)
VALUES
    ('Whiskers', 2, 2, 'F', 'Persian', 'Excellent health, spayed, regular grooming needed', 'Calm and affectionate, loves to cuddle', 'Indoor living required, daily grooming commitment', 0, 1),
    ('Mittens', 2, 3, 'F', 'Siamese', 'Good health, spayed, vocal and active', 'Talkative and social, very attached to people', 'Interactive owner needed, indoor only', 0, 4),
    ('Oliver', 2, 1, 'M', 'British Shorthair', 'Healthy, neutered, playful kitten', 'Energetic and curious, loves toys and climbing', 'Cat-proofed home, toys and scratching posts required', 0, 3),
    ('Shadow', 2, 6, 'M', 'Domestic Shorthair', 'Senior cat, neutered, mild kidney issues managed with diet', 'Gentle and quiet, prefers peaceful environment', 'Calm home, experience with senior cats helpful', 0, 4),
    ('Ginger', 2, 2, 'F', 'Maine Coon', 'Excellent health, spayed, large breed', 'Friendly giant, good with other pets', 'Space for large cat, regular grooming needed', 0, 2);

-- 插入宠物数据 (鸟类)
INSERT INTO `pet` (`name`, `type_id`, `age`, `gender`, `breed`, `health_status`, `personality_description`, `adoption_requirements`, `adopted_status`, `seller_id`)
VALUES
    ('Tweety', 3, 2, 'U', 'Canary', 'Healthy, beautiful singer', 'Sweet and melodious, sings beautifully in the morning', 'Quiet environment, proper cage and diet', 0, 3),
    ('Polly', 3, 5, 'F', 'African Grey Parrot', 'Good health, very intelligent', 'Talkative and smart, can learn many words', 'Experienced bird owner, lots of interaction time', 0, 4),
    ('Kiwi', 3, 1, 'M', 'Budgie', 'Young and healthy, active', 'Playful and social, loves to chirp', 'Appropriate cage size, daily interaction', 0, 3);

-- 插入宠物数据 (小型哺乳动物)
INSERT INTO `pet` (`name`, `type_id`, `age`, `gender`, `breed`, `health_status`, `personality_description`, `adoption_requirements`, `adopted_status`, `seller_id`)
VALUES
    ('Nibbles', 4, 1, 'M', 'Rabbit', 'Healthy, neutered, litter trained', 'Gentle and friendly, loves vegetables', 'Indoor housing, bunny-proofed space, hay and vegetables', 0, 2),
    ('Squeaky', 4, 0, 'F', 'Guinea Pig', 'Young and healthy, social animal', 'Sweet and vocal, loves companionship', 'Pair adoption preferred, proper cage and diet', 0, 3),
    ('Whisker', 4, 1, 'M', 'Hamster', 'Healthy, active at night', 'Cute and independent, loves to run on wheel', 'Proper hamster habitat, quiet daytime environment', 0, 4);

-- 插入宠物图片 (狗)
INSERT INTO `pet_image` (`pet_id`, `url`, `caption`, `is_primary`)
VALUES
    (1, 'https://images.unsplash.com/photo-1587300003388-59208cc962cb?w=400', 'Buddy playing in the park', 1),
    (1, 'https://images.unsplash.com/photo-1552053831-71594a27632d?w=400', 'Buddy portrait', 0),
    (2, 'https://images.unsplash.com/photo-1633722715463-d30f4f325e24?w=400', 'Max happy face', 1),
    (2, 'https://images.unsplash.com/photo-1612536908291-0de8ecf6e5cf?w=400', 'Max playing fetch', 0),
    (3, 'https://images.unsplash.com/photo-1568572933382-74d440642117?w=400', 'Luna sitting pretty', 1),
    (4, 'https://images.unsplash.com/photo-1505628346881-b72b27e84530?w=400', 'Charlie exploring', 1),
    (5, 'https://images.unsplash.com/photo-1587402092301-725e37c70fd8?w=400', 'Bella herding', 1);

-- 插入宠物图片 (猫)
INSERT INTO `pet_image` (`pet_id`, `url`, `caption`, `is_primary`)
VALUES
    (6, 'https://images.unsplash.com/photo-1574158622682-e40e69881006?w=400', 'Whiskers relaxing', 1),
    (6, 'https://images.unsplash.com/photo-1573865526739-10c1d3a1f0cc?w=400', 'Whiskers portrait', 0),
    (7, 'https://images.unsplash.com/photo-1513360371669-4adf3dd7dff8?w=400', 'Mittens looking regal', 1),
    (8, 'https://images.unsplash.com/photo-1606214174585-fe31582dc6ee?w=400', 'Oliver playing', 1),
    (9, 'https://images.unsplash.com/photo-1519052537078-e6302a4968d4?w=400', 'Shadow resting', 1),
    (10, 'https://images.unsplash.com/photo-1572688484438-313a6e50c333?w=400', 'Ginger majestic', 1);

-- 插入宠物图片 (鸟类)
INSERT INTO `pet_image` (`pet_id`, `url`, `caption`, `is_primary`)
VALUES
    (11, 'https://images.unsplash.com/photo-1552728089-57bdde30beb3?w=400', 'Tweety singing', 1),
    (12, 'https://images.unsplash.com/photo-1580859690506-e5e4895d25f7?w=400', 'Polly talking', 1),
    (13, 'https://images.unsplash.com/photo-1559054663-e8d23211b494?w=400', 'Kiwi on perch', 1);

-- 插入宠物图片 (小型哺乳动物)
INSERT INTO `pet_image` (`pet_id`, `url`, `caption`, `is_primary`)
VALUES
    (14, 'https://images.unsplash.com/photo-1585110396000-c9ffd4e4b308?w=400', 'Nibbles eating', 1),
    (15, 'https://images.unsplash.com/photo-1548681528-6a5c45b66b42?w=400', 'Squeaky portrait', 1),
    (16, 'https://images.unsplash.com/photo-1425082661705-1834bfd09dca?w=400', 'Whisker in habitat', 1);

-- 插入疫苗记录
INSERT INTO `vaccination_record` (`pet_id`, `vaccine_name`, `date_administered`, `notes`)
VALUES
    (1, 'Rabies', '2024-06-01', 'Next due 2025-06-01'),
    (1, 'DHPP', '2024-06-01', 'Distemper, Hepatitis, Parvovirus, Parainfluenza'),
    (2, 'Rabies', '2024-07-01', 'Next due 2025-07-01'),
    (2, 'DHPP', '2024-07-01', 'All core vaccines up to date'),
    (3, 'Rabies', '2023-05-15', 'Due for renewal'),
    (3, 'DHPP', '2024-05-15', 'Recent booster'),
    (4, 'Rabies', '2024-08-10', 'Current'),
    (5, 'Rabies', '2024-04-20', 'Next due 2025-04-20'),
    (6, 'FVRCP', '2024-05-15', 'Feline viral rhinotracheitis, calicivirus, panleukopenia'),
    (6, 'Rabies', '2024-05-15', 'Up to date'),
    (7, 'FVRCP', '2024-03-20', 'Core vaccines current'),
    (8, 'FVRCP', '2024-09-01', 'Kitten series complete'),
    (9, 'FVRCP', '2023-06-10', 'Senior cat, maintained schedule'),
    (10, 'FVRCP', '2024-06-15', 'All vaccinations current');

-- 插入领养申请
INSERT INTO `adoption_request` (`request_number`, `user_id`, `pet_id`, `address`, `occupation`, `experience`, `status`)
VALUES
    ('REQ-0001', 1, 1, '123 Test St, Test City', 'Engineer', 'Has kept cats and dogs for 5 years', 'PENDING'),
    ('REQ-0002', 2, 6, '456 Oak Ave, Springfield', 'Teacher', 'Experienced with cats, had Persian before', 'APPROVED'),
    ('REQ-0003', 3, 3, '789 Maple Dr, Riverside', 'Veterinarian', 'Professional experience with all breeds', 'APPROVED'),
    ('REQ-0004', 4, 8, '321 Pine St, Lakeside', 'Software Developer', 'First time cat owner, researched extensively', 'PENDING');

-- 插入领养环境照片
INSERT INTO `adoption_env_photos` (`request_id`, `url`, `description`)
VALUES
    (1, 'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400', 'Living room with pet area'),
    (1, 'https://images.unsplash.com/photo-1556912173-46c336c7fd55?w=400', 'Backyard with fence'),
    (2, 'https://images.unsplash.com/photo-1556911220-bff31c812dba?w=400', 'Cozy indoor space'),
    (3, 'https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=400', 'Spacious living area'),
    (4, 'https://images.unsplash.com/photo-1556912167-f556f1f39faa?w=400', 'Cat-friendly apartment');

-- 插入消息通知
INSERT INTO `message` (`user_id`, `message_type`, `message_content`, `is_read`)
VALUES
    (1, 'NOTIFICATION', 'Your adoption application REQ-0001 for Buddy has been received and is under review.', 0),
    (2, 'NOTIFICATION', 'Congratulations! Your adoption application REQ-0002 for Whiskers has been approved.', 1),
    (3, 'NOTIFICATION', 'Good news! Your adoption application REQ-0003 for Luna has been approved.', 1),
    (4, 'NOTIFICATION', 'Your adoption application REQ-0004 for Oliver is being reviewed.', 0),
    (1, 'SYSTEM', 'Welcome to the Pet Adoption Platform! Browse available pets and submit applications.', 1),
    (2, 'NOTIFICATION', 'Please schedule a meet-and-greet with Whiskers at your earliest convenience.', 0);

-- 插入评价
INSERT INTO `evaluation` (`user_id`, `pet_id`, `health_rating`, `process_rating`, `service_rating`, `comment`)
VALUES
    (2, 6, 5, 5, 5, 'Whiskers is absolutely wonderful! The adoption process was smooth and the staff was very helpful. Highly recommend!'),
    (3, 3, 5, 4, 5, 'Luna is a perfect fit for our family. She is well-trained and gentle. The process took a bit longer than expected but worth it.');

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
    (1, 'USER', 1, 'Hello, I am interested in Buddy. Is he still available?'),
    (1, 'SELLER', 1, 'Yes, Buddy is still available! He is a wonderful dog. Would you like to schedule a meet-and-greet?'),
    (1, 'USER', 1, 'That would be great! What times are available this week?'),
    (2, 'USER', 2, 'Hi, I would like to know more about Whiskers grooming needs.'),
    (2, 'SELLER', 1, 'Whiskers requires daily brushing due to her long Persian coat. We can provide grooming tips during adoption.'),
    (2, 'USER', 2, 'Perfect! I have experience with Persian cats. I will submit an application.'),
    (3, 'USER', 3, 'Is Luna good with other dogs? I have a small terrier at home.'),
    (3, 'SELLER', 1, 'Luna has been socialized with other dogs and generally does well. We recommend a supervised introduction.'),
    (4, 'USER', 4, 'What kind of toys does Oliver like?'),
    (4, 'SELLER', 3, 'Oliver loves feather wands and laser pointers! He is very playful and energetic.');

-- 查询验证
SELECT 'Data insertion completed successfully!' AS status;
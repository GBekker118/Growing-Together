using GrowingTogetherAPI.Models;

namespace GrowingTogetherAPI.Services
{
    public class UpdateServiceBaby
    {
        public static BabyWeeklyUpdate WeeklyMessage(int weeks)
        {
            if(weeks == 1)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 1,
                    Title = "-",
                    Overview = "There is no baby yet."
                };
            }
            else if(weeks == 2)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 2,
                    Title = "-",
                    Overview = "No baby yet, but an egg has been released and is ready to be fertilized!"
                };
            }
            else if (weeks == 3)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 3,
                    Title = "Implantation",
                    Overview = "Cells are multiplying\r\nYour developing baby is a tiny ball of several hundred cells that are multiplying and burrowing into the lining of your uterus. The cells in the middle will become the embryo. The cells on the outside will become the placenta, the pancake-shaped organ that delivers oxygen and nutrients to your baby and carries away waste.\r\n\r\nConnecting to you\r\nYour baby-to-be is receiving oxygen and nutrients (and discarding waste) through a primitive circulation system made up of microscopic tunnels that connect to the blood vessels in your uterine wall. The placenta will eventually take over this task around the end of the first trimester."
                };
            }
            else if (weeks == 4)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 4,
                    Title = "Growing Fast!",
                    Overview = "Now that your little embryo has implanted in your uterus, cells are multiplying rapidly and taking on different functions. Your baby-to-be consists of two layers (called the hypoblast and the epiblast) from which all of the organs will begin to develop over the next six weeks.\r\n\r\nThis is the time when your baby will be most vulnerable to anything that might interfere with development, so be sure to steer clear of alcohol, smoking, drugs, and unsafe chemicals.\r\n\r\nAlso, watch out for overheating. High temperatures, especially early in pregnancy, have been associated with increased risk of neural tube defects. That's why saunas, steam baths, and hot tubs aren't recommended during pregnancy.\r\n\r\nPrimitive placenta\r\nYour embryo's outer cells are tunneling into the lining of your uterus. Spaces form within this layer for your blood to flow into so that you'll be able to provide nutrients and oxygen to your growing baby.\r\n\r\nAmniotic sac and yolk sac\r\nThere's now an amniotic sac surrounding your embryo – it contains amniotic fluid and will cushion your baby as they grow. Your tiny embryo also has a yolk sac, which temporarily provides nourishment and makes cells that turn into the umbilical cord, gastrointestinal system, and reproductive organs."
                };
            }
            else if (weeks == 5)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 5,
                    Title = "Brain and Heart Development",
                    Overview = "Tiny embryo\r\nDeep in your uterus an embryo is growing at a furious pace, and it looks more like a tadpole than a human. The embryo is made up of three layers – the ectoderm, the mesoderm, and the endoderm – which will later form all of the organs and tissues.\r\n\r\nBrain development\r\nYour baby's brain, spinal cord, and nerves form from the neural tube, which is starting to develop from the embryo's top layer – the ectoderm. This layer will also give rise to skin, hair, nails, mammary and sweat glands, and tooth enamel.\r\n\r\nHeart development\r\nThe heart and circulatory system begin to form in the embryo's middle layer, or mesoderm. The mesoderm will also form your baby's muscles, cartilage, bone, and the tissue under the skin.\r\n\r\nLungs and gut\r\nThe third layer, or endoderm, will become the lungs, intestines, and early urinary system, as well as the thyroid, liver, and pancreas. In the meantime, the primitive placenta and umbilical cord, which deliver nourishment and oxygen to your baby, are already on the job."
                };
            }
            else if (weeks == 6)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 6,
                    Title = "Heart goes Ba-dum Ba-dum!",
                    Overview = "Heartbeat\r\nThere's cardiac activity in your baby's developing heart. You'll see the cells flickering if you have a vaginal ultrasound in the next few weeks. Starting at 10 to 12 weeks, your provider will listen to your baby's heartbeat at every prenatal appointment using a handheld Doppler.\r\n\r\nEyes, nose, mouth, and ears\r\nThere are dark spots where your baby's eyes and nostrils are starting to form. Emerging ears are marked by small depressions on the sides of the head. Inside their tiny mouth, the tongue and vocal cords are beginning to develop.\r\n\r\nArms and legs\r\nYour baby's arms and legs begin as tiny paddles that will lengthen and grow into limbs. The backbone extends into a small tail that will disappear within a few weeks."
                };
            }
            else if (weeks == 7)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 7,
                    Title = "We have a face!",
                    Overview = "Your baby's little features – eyes, nose, mouth, and ears – are starting to look more defined. Arm and leg buds are growing longer.\r\n\r\nYour baby's eyes\r\nThe main parts of the eye that allow your baby to see – the cornea, iris, pupil, lens, and retina – start developing this week, and they're almost fully formed just a few weeks later.\r\n\r\nYour baby's digestive system\r\nYour baby's stomach and esophagus start to form. The esophagus is the tube that moves food from your baby's mouth to the stomach.\r\n\r\nYour baby's liver and pancreas are also starting to develop this week.\r\n\r\nBrain development\r\nThe neural tube that becomes your baby's spinal column and brain has formed and closed on both ends, with your baby's brain at the top. It's now made up of three areas (forebrain, midbrain, and hindbrain). Amazingly, your baby's brain gains 250,000 cells per minute, on average, throughout the course of pregnancy."
                };
            }
            else if (weeks == 8)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 8,
                    Title = "Let's get a Movin'!",
                    Overview = "Baby movements\r\nYour baby is moving! These first movements are more like spontaneous twitches and stretches. They start at about 7 to 8 weeks and are visible on ultrasound. You won't feel your baby move until sometime between 16 and 22 weeks, though. Until then, your baby's movements aren't strong enough for you to notice.\r\n\r\nGetting ready to breathe\r\nYour baby's respiratory system is forming. Breathing tubes extend from your baby's throat to the branches of their developing lungs.\r\n\r\nNerve network\r\nA network of nerves is spreading through your baby's body, making connections not only with each other but also with muscles and other tissues, as well as organs like the eyes and ears."
                };
            }
            else if (weeks == 9)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 9,
                    Title = "Baby Teeth",
                    Overview = "Teeth are budding\r\nTen tiny tooth buds are developing within each band of gums. (They'll transform into the 20 \"baby teeth\" that eventually fall out during childhood.) Next week, the teeth start to harden and connect to your baby's jaw. You'll see these pearly whites start to poke out when your baby gets a first tooth, usually between 4 and 7 months old. Some babies are born with a tooth, but this is rare.\r\n\r\nYour baby's heart\r\nThe four chambers of your baby's heart have formed. If you expect to hear the familiar, steady \"lub-dub\" sound of a human heartbeat at a prenatal appointment, you're in for a surprise. Many people describe the sound of their baby's heartbeat as similar to the thunder of galloping horses. That's because your baby's heart beats about twice as fast as yours does.\r\n\r\nThe placenta takes over\r\nYour body is not only growing a new baby, but also a new organ – the placenta, which is attached to your uterus and connected to your baby through the umbilical cord. Your placenta is developed enough now to take over most of the critical job of producing hormones that help your baby grow and develop. By the end of your pregnancy, it will be about 9 inches in diameter and an inch thick, not unlike a large pancake. Some moms choose to eat the placenta after birth, though the benefits of this haven't been proven."
                };
            }
            else if (weeks == 10)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 10,
                    Title = "We can see!",
                    Overview = "Your baby's eyes\r\nThe main parts of the eye that enable your baby's vision – the cornea, iris, pupil, lens, and retina – are fully formed. Eyelids cover your baby's eyes, and they'll stay shut until you're 27 weeks pregnant.\r\n\r\nYour baby has teeth!\r\nYour baby's teeth are starting to harden and connect to the jaw bone. A few babies are born with a tooth or two, but most don't sprout a first tooth until 6 to 10 months old.\r\n\r\nEarly brain development\r\nYour baby's forehead temporarily bulges with their developing brain and sits very high on their head, which measures half the length of their body. Synapses in your baby's spinal cord allow them to move their limbs and fingers."
                };
            }
            else if (weeks == 11)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 11,
                    Title = "Is it a Boy? Is it a Girl?",
                    Overview = "Your baby's fingers and toes\r\nYour baby's tiny fingers and toes have lost their webbing and are distinct – and longer.\r\n\r\nOrgans are working\r\nAs you reach the end of the first trimester, all your baby's vital organs are in place, and many have already started to function. The liver is making red blood cells, kidneys are making urine, and the pancreas starts making insulin. The four chambers of your baby's heart are fully formed, and your baby's heart is beating.\r\n\r\nGenitals are forming\r\nBy the end of this week, your baby's genitals will start developing. The external sex organs – the penis and scrotum in boys, the clitoris and labia in girls – don't start to differ from each other until about 11 weeks. And even then, it takes several more weeks to be able to easily see the difference between boys and girls on an ultrasound."
                };
            }
            else if (weeks == 12)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 12,
                    Title = "Tiny Movements for a Tiny Baby",
                    Overview = "Small movements\r\nThis week, your baby can open and close their hands (making a fist) and curl their toes.\r\n\r\nTiny fingernails\r\nYour baby has itsy bitsy nails growing on their fingers and toes.\r\n\r\nYour baby's intestines\r\nThe stomach and esophagus started forming around 7 weeks of pregnancy, and your baby's intestines grew so fast that they protruded into the umbilical cord. Soon, the abdominal wall will close and their intestines will make their way inside their abdomen."
                };
            }
            else if (weeks == 13)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 13,
                    Title = "Pee and Poo",
                    Overview = "Your baby can pee!\r\nYour baby has started swallowing amniotic fluid and excreting urine, recycling the full volume of fluid every few hours.\r\n\r\nMaking meconium\r\nAs your baby swallows amniotic fluid, they also produce meconium. This black, sticky substance accumulates in the bowels, and becomes your newborn's first poop.\r\n\r\nTeeth and bones\r\nBones are beginning to harden in your baby's skeleton, especially longer bones and the skull. Your baby's teeth and bones are becoming denser."
                };
            }
            else if (weeks == 14)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 14,
                    Title = "We've got hair!",
                    Overview = "Making faces\r\nThanks to brain impulses, your baby's facial muscles are getting a workout. Those tiny features can squint, frown, and grimace. Your baby is also making sucking and chewing movements.\r\n\r\nGrowing hair\r\nSoft baby hair is coming: Hair follicles have started to form deep in your baby's skin. Around 20 weeks, fine downy hair will sprout from these follicles on your baby's eyebrows, upper lip, and chin.\r\n\r\nYour active baby\r\nThough you can't feel those tiny punches and kicks yet, your baby is quite active and has flexible hands and feet.\r\n\r\nThey grow so fast!\r\nYou may wonder why this week's fetal length measurement (below) is so much bigger than last week's. Your baby hasn't doubled in length in a week – there's just a change in how they're measured at 14 weeks (from head to bottom to head to toe)."
                };
            }
            else if (weeks == 15)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 15,
                    Title = "Let me taste that!",
                    Overview = "Sense of taste\r\nYour baby is forming taste buds, and nerves begin connecting them to the brain. By about 20 weeks, your baby's taste buds will be fully formed. During pregnancy, molecules of what you eat pass through your bloodstream and make it into your amniotic fluid. But your baby doesn't actually taste what you're eating – so don't worry that they won't enjoy what you're having for dinner.\r\n\r\nBaby movement\r\nYour baby's legs are growing longer than their arms now, and they can move all of their joints and limbs. Your active baby is moving constantly, though you can't feel it yet.\r\n\r\nYour baby's face\r\nYour baby is looking more like a little person, with eyelids, eyebrows, eyelashes, nails, hair, and well-defined fingers and toes. If you could see inside your womb, you'd catch your baby sucking a thumb, yawning, stretching, and making faces."
                };
            }
            else if (weeks == 16)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 16,
                    Title = "Soft Skin",
                    Overview = "Delicate baby skin\r\nYour baby's skin is thin and translucent. It will thicken and develop as your pregnancy progresses, but will continue to be almost transparent for quite some time.\r\n\r\nScalp patterning\r\nOn your baby's scalp, hair follicles are forming a pattern that will remain for life. This patterning sets the stage for how your baby's hair will grow. New hair follicles don't form after birth, so babies are born with all the hair follicles they'll ever have.\r\n\r\nHeart at work\r\nYour baby's heart is now pumping about 25 quarts of blood each day, and this amount will continue to increase as your little one develops."
                };
            }
            else if (weeks == 17)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 17,
                    Title = "Bones",
                    Overview = "Your baby's bones\r\nYour baby's skeleton is changing from soft cartilage to bone. Support your baby's bone health (and your own) by eating calcium-rich foods. Getting enough calcium also reduces your risk of hypertension and preeclampsia.\r\n\r\nThe umbilical cord\r\nThe umbilical cord – your baby's lifeline to the placenta – is growing stronger and thicker. By the end of pregnancy, it will be 19 to 24 inches long and an inch thick. The umbilical cord delivers nutrients to your baby and ferries away waste products.\r\n\r\nYour baby's skin\r\nSweat glands are starting to develop. And by next week, the layers of your baby's skin will be fully formed."
                };
            }
            else if (weeks == 18)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 18,
                    Title = "Gender Reveal",
                    Overview = "Your baby's face\r\nYour baby's ears, nose, and lips are all recognizable on an ultrasound. Eyelids, eyebrows, eyelashes, nails, and hair are formed, too!\r\n\r\nLungs branching out\r\nIn your baby's lungs, the smallest tubes (bronchioles) start to develop. At the end of these tiny tubes, respiratory sacs begin to appear. By the time your baby is born, these sacs will become enmeshed with tiny blood vessels that allow oxygen and carbon dioxide to flow in and out.\r\n\r\nGirl and boy parts\r\nIf you're having a girl, her uterus and fallopian tubes are formed and in place. If you're having a boy, his genitals are visible now."
                };
            }
            else if (weeks == 19)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 19,
                    Title = "Our Five Senses",
                    Overview = "Fingerprints\r\nThe skin on your baby's fingers and toes has formed distinct patterns. These fingerprints (and toeprints) are now permanent and unique – even among identical twins!\r\n\r\nYour baby's senses\r\nYour baby's sensory development is exploding. Their brain is designating specialized areas for smell, taste, hearing, vision, and touch.\r\n\r\nVernix caseosa\r\nA white, waxy coating called vernix caseosa is forming on your baby's skin. Vernix has many benefits: It protects and moisturizes your baby's skin, protects against harmful bacteria, and helps the lungs and digestive tract develop."
                };
            }
            else if (weeks == 20)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 20,
                    Title = "Hiccups",
                    Overview = "Baby hiccups\r\nIf you notice some baby movements that feel like subtle, rhythmic jerking, don't worry – baby hiccups in the womb are totally normal. Many expecting moms start to feel baby hiccups around the same time they feel other fetal movements, typically between 16 and 22 weeks.\r\n\r\nYour baby can taste\r\nMany of your baby's taste buds can now transmit taste signals to their brain, and your baby is swallowing molecules of the food you eat that have passed through your blood into your amniotic fluid. Researchers aren't positive whether babies can taste these molecules, but some research indicates that what you eat during pregnancy can influence the foods your baby prefers later."
                };
            }
            else if (weeks == 21)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 21,
                    Title = "What a Sucker",
                    Overview = "Your baby's taste buds\r\nYour baby has working taste buds and can taste what you eat when they swallow your amniotic fluid.\r\n\r\nSucking reflex\r\nYour baby's sucking reflex is starting to develop, and your baby can suck their thumb. (You may have seen this on an ultrasound!)\r\n\r\nYour baby's skin\r\nSmooth, gorgeous skin is in your baby's future – but for now, their skin is wrinkled and translucent. It appears red because of visible blood vessels."
                };
            }
            else if (weeks == 22)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 22,
                    Title = "It's a Hairy Situation",
                    Overview = "Your baby's hair\r\nBaby hair is visible on your little one's head. It's thin now, but may be thick and lustrous by the end of pregnancy. Your baby has eyebrows now, as well as lanugo (soft, fine body hair) on their back, ears, shoulders, and forehead.\r\n\r\nHearing your heartbeat\r\nYour baby may be able to hear sounds from inside your body, such as noises from your breathing, heartbeat, and digestion. These sounds will grow louder as your baby's hearing improves. And once your little one is born, they may sleep better with a sound machine that makes whooshing and thumping sounds similar to the ones they're used to hearing.\r\n\r\nBaby fat\r\nA layer of fat is forming under your baby's skin. Someday you'll kiss your little one's chubby rolls, but for now, your baby's body is still very skinny."
                };
            }
            else if (weeks == 23)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 23,
                    Title = "Hearing",
                    Overview = "Hearing you\r\nYour baby can hear sounds from outside your body now, such as your voice or your partner's. Research shows babies learn to recognize their mother's voice inside the womb, and show a clear preference for her voice over others.\r\n\r\nYour baby's digestive system\r\nThe wave-like movements that propel food along your baby's digestive tract begin now. As with swallowing, it's just practice for your baby's system at this point since there's no actual food to move.\r\n\r\nBaby movement\r\nThose subtle flutters you've noticed may begin to feel stronger. Instead of something like butterfly wings, baby movements will evolve into gentle kicks and jabs. At 23 weeks, you can begin making note of patterns associated with your baby's movement. Are they more active after you eat? Do they get a little wild when you lie down for the night?"
                };
            }
            else if (weeks == 24)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 24,
                    Title = "Raise a Brow",
                    Overview = "Your baby's lungs\r\nRespiratory sacs at the tips of the smallest branches of your baby's lungs are growing and multiplying, adding more surface area for the exchange of oxygen and carbon dioxide.\r\n\r\nGaining weight\r\nYour baby cuts a pretty lean figure at this point, but their body is filling out proportionally, and soon they'll start to plump up. Their skin is still thin and translucent.\r\n\r\nRaising an eyebrow\r\nTiny eyebrows grew on your baby's face just a few weeks ago. Now your baby may practice working their facial muscles and raising them."
                };
            }
            else if (weeks == 25)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 25,
                    Title = "Putting on the Weight!",
                    Overview = "Gaining baby fat\r\nYour baby will soon exchange that long, lean look for some baby fat. Wrinkled skin will begin to smooth out, and they'll start to look more and more like a newborn.\r\n\r\nYour baby's hair\r\nYour baby is growing more hair – and if you could see it, you'd be able to discern its color and texture.\r\n\r\nSleeping like a baby\r\nYour baby spends most of their time sleeping, and cycles between rapid eye movement (REM) sleep and non-REM sleep every 20 to 40 minutes."
                };
            }
            else if (weeks == 26)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 26,
                    Title = "We hear you Mama",
                    Overview = "Your baby's lungs\r\nYour baby has started to inhale and exhale small amounts of amniotic fluid, which is essential for lung development.\r\n\r\nResponding to sounds\r\nYour baby can hear your voice and may even respond to it with changes in their heartbeat, breathing, and movement. If a noise is particularly loud, your baby may startle – and you might feel your baby move. Ultrasounds have also caught changes in babies' facial expressions when they hear music.\r\n\r\nTesticles dropping\r\nIf you're having a boy, his testicles have begun to descend into his scrotum – a trip that will take about two to three months."
                };
            }
            else if (weeks == 27)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 27,
                    Title = "Hiccups",
                    Overview = "Opening their eyes\r\nYour baby's eyes can now open and close! Your baby may move in response to light: If you shine a flashlight at your tummy, you might feel a burst of flutters and wiggles.\r\n\r\nHiccups in the womb\r\nAny tiny, rhythmic movements you feel are likely fetal hiccups. Each episode usually lasts only a few moments, and they're totally normal, so relax and enjoy the strange sensation.\r\n\r\nGetting ready to breathe\r\nYour baby's lungs are making surfactant. This liquid substance helps the alveoli (tiny air sacs in the lungs) remain open, which makes it possible for your baby to breathe after birth."
                };
            }
            else if (weeks == 28)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 28,
                    Title = "Big Brains",
                    Overview = "Your baby's brain\r\nYour baby's brain will triple in weight this trimester. The cerebrum will develop deep, convoluted grooves that provide extra surface area without taking up more room in the skull.\r\n\r\nYour baby's senses\r\nYour baby's senses of hearing, smell, and touch are developed and functional.\r\n\r\nYour baby's nervous system\r\nAt 28 weeks, your baby's autonomic nervous system (which controls involuntary movements) is taking on new tasks. Specifically, it's starting to control your baby's body temperature and manage rhythmic breathing movements, which develop and strengthen your baby's lungs."
                };
            }
            else if (weeks == 29)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 29,
                    Title = "Big Bones",
                    Overview = "Building bone strength\r\nYour baby's bones are soaking up lots of calcium as they harden, so be sure to drink your milk (or find another good source of calcium, such as cheese, yogurt, or enriched orange juice). About 250 milligrams of calcium are deposited in your baby's skeleton each day.\r\n\r\nNerve protection\r\nA protective covering of myelin begins to form around your baby's nerves during this trimester, a process that will continue after your baby's born.\r\n\r\nPreparing to breathe\r\nYour baby's respiratory system is still developing. Their lungs are producing surfactant, a liquid that helps keep the alveoli open. By 35 weeks, your baby will be making enough surfactant to allow them to breathe air at birth."
                };
            }
            else if (weeks == 30)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 30,
                    Title = "Melanin Baby!",
                    Overview = "Your baby's skin\r\nYour baby's skin cells are making melanin, which gives skin its color. (The more melanin cells produce, the darker the skin.) But most melanin production doesn't happen until after birth. Your baby's permanent skin tone will be fully developed around 6 months old.\r\n\r\nYour baby's hair\r\nYour little one may now have more hair on their head and less everywhere else. Lanugo – the fine hair that started growing on your baby's body a few months ago – will mostly fall out before they're born.\r\n\r\nYour baby's eyes\r\nYour baby can open their eyes wide, and may be able to see dim shapes. By 31 weeks, the pupils are able to constrict and expand, allowing the eyes to let in more or less light."
                };
            }
            else if (weeks == 31)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 31,
                    Title = "Getting Chonky",
                    Overview = "Fattening up\r\nYour baby's body is beginning to plump up as needed fat accumulates underneath their skin. For the rest of your pregnancy, your baby will be packing on the pounds in preparation for birth.\r\n\r\nYour baby's movements\r\nYour baby can stretch, kick, and somersault – in fact, their dramatic motions may be keeping you up at night. Take comfort: All this fetal movement is a sign that your baby is active and healthy.\r\n\r\nGetting ready to breathe\r\nYour baby's lungs are developing rapidly, but they won't be ready to breathe air until about 36 weeks. (They need more time to produce surfactant, a substance that keeps the lungs inflated.) If your baby is premature, they'll get some extra help breathing at birth. And if you're at risk for preterm labor, you may be offered steroid shots to speed up your baby's lung development.\r\n\r\nYour baby's brain\r\nBrain development kicks into high gear in the last trimester as your baby's brain triples in weight. Also, the cerebrum develops deep grooves that provide extra surface area without taking up more room in the skull."
                };
            }
            else if (weeks == 32)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 32,
                    Title = "Practicing Breathing",
                    Overview = "Storing minerals\r\nYour baby's body is stashing away important minerals such as iron, calcium, and phosphorus. The iron stores your baby builds now last for the first 6 months of life, until your little one starts eating solid foods.\r\n\r\nYour baby's lungs\r\nBy next month, your baby's lungs will be fully formed. For now, your baby is practicing breathing by inhaling and exhaling amniotic fluid.\r\n\r\nYour baby's genitalia\r\nIf you're having a boy, his external genitalia is formed and his testicles have started descending to the scrotum. If you're having a girl, her uterus and ovaries are in place with all the eggs she'll have."
                };
            }
            else if (weeks == 33)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 33,
                    Title = "Getting Chubbier",
                    Overview = "Skull flexibility\r\nThe bones in your baby's skull aren't fused together, which allows them to move and slightly overlap. This makes it easier for your baby to fit through the birth canal (the channel formed by your cervix, vagina, and vulva). The pressure on their head during birth is so intense that many babies are born with a pointy head! The skull bones don't entirely fuse until early adulthood, so they can grow as your baby's brain and other tissue expands during infancy and childhood.\r\n\r\nYour baby's skin\r\nYour little one is rapidly losing that wrinkled look. Their baby skin is less red and transparent – it's becoming soft and smooth as your little one plumps up in preparation for birth.\r\n\r\nBaby movement\r\nIt's getting snug in your womb, so your baby isn't doing as many somersaults, but the amount of movement you feel should remain about the same. After your baby moves to a head-down position in preparation for birth, you may feel kicks in new places, like underneath your ribs on one side or the other."
                };
            }
            else if (weeks == 34)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 34,
                    Title = "Fingernails Complete",
                    Overview = "Growing nails\r\nAt 34 weeks, your baby's fingernails have grown to the end of their fingertips. Their toenails will reach the tip of their toes at 38 weeks. (Get those infant nail clippers ready!)\r\n\r\nChubby limbs\r\nYour baby is fattening up everywhere, and their arms and legs are starting to fill out beautifully.\r\n\r\nYour baby's senses\r\nYour baby can respond to sounds, light, and touch. By next week, your baby's ears will be fully formed."
                };
            }
            else if (weeks == 35)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 35,
                    Title = "Final Growth Phase",
                    Overview = "Amniotic fluid\r\nYour baby is cushioned and protected by about a quart of amniotic fluid. It increases during pregnancy until about 36 weeks, then gradually decreases until you give birth.\r\n\r\nPoop and pee\r\nYour baby's kidneys are fully developed now – they've actually been making urine since you were 13 weeks pregnant. (Your baby pees into the amniotic fluid!) Your baby's first bowel movement (called meconium) is building up in their intestines.\r\n\r\nSleep patterns\r\nYour baby now has distinct sleeping patterns. You may start to recognize these cycles: You'll probably feel your baby moving more when they're awake and less when they're asleep."
                };
            }
            else if (weeks == 36)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 36,
                    Title = "Head Down",
                    Overview = "Your baby's lungs\r\nYour baby's lungs are ready for the outside world! When your newborn inhales for the first time – within about 10 seconds after delivery – their lungs expand, and any fluid remaining in the alveoli is replaced with air.\r\n\r\nBaby bones are hardening\r\nYour baby's bones are hardening, though they're still softer than an adult's. Some are made entirely of flexible cartilage that's gradually replaced by bone throughout childhood. Fun fact: Newborns are born with more than 275 bones, but adults have only 206. That's because some bones fuse together over time.\r\n\r\nMaking meconium\r\nYour baby's shedding most of their downy covering of hair (lanugo), as well as the waxy substance (vernix caseosa) that protected their skin in the womb. Your baby swallows both of these substances, along with other secretions, creating a blackish mixture called meconium that you'll see in their first few poops."
                };
            }
            else if (weeks == 37)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 37,
                    Title = "Pretty Eyes",
                    Overview = "Your baby's hair\r\nMany babies have a full head of hair at birth, with locks from 1/2 inch to 1 1/2 inches long. Of course, some babies sport only peach fuzz. Don't be surprised if your baby's hair isn't the same color as yours. Also, it may fall out within the first six months and grow back a different color and texture!\r\n\r\nYour baby's eyes\r\nYou may not see your baby's true eye color at birth. Some babies are born with their final eye color, but other newborns have dark blue or slate-gray eyes that gradually change to blue, green, hazel, or brown over the first year.\r\n\r\nGaining weight\r\nYour baby is continuing to put on weight, and the added fat is smoothing out their skin. A padding of fat will help keep them warm after birth."
                };
            }
            else if (weeks == 38)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 38,
                    Title = "Fine-Tuning",
                    Overview = "Baby nails\r\nYour baby's fingernails and toenails are fully formed – toenails have reached the tips of your baby's toes, and their fingernails may extend beyond their fingertips. Your baby may need a nail trim soon after birth, so get those baby nail clippers ready!\r\n\r\nLooking good\r\nYour baby is ready for their first pictures: They have a nice layer of fat for smooth skin, they've shed most of their lanugo (except perhaps some on their upper arms and shoulders), and they may have more hair on their head, too."
                };
            }
            else if (weeks == 39)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 39,
                    Title = "Ready to Meet You",
                    Overview = "Still plumping up\r\nYour little one continues to build a layer of fat to help control their body temperature after birth. It's likely that your baby already measures about 20 inches and weighs just over 7 pounds. (Boys tend to be slightly heavier than girls.)\r\n\r\nReady to interact with you\r\nYour baby has a firm grasp, which you'll soon be able to test when you hold their hand for the first time! Your baby also has coordinated reflexes, can turn their head, and will be able to see your face once they're born. Newborns can see about 6 to 10 inches away."
                };
            }
            else if (weeks == 40)
            {
                return new BabyWeeklyUpdate
                {
                    Week = 40,
                    Title = "Birth Week!",
                    Overview = "How big will your baby be?\r\nn South Africa, a full-term newborn baby typically weighs about 3.5 kg (≈ 7 lb 11 oz) and falls within a normal range of roughly 2.5 kg to 4.25 kg.The average length is around 48 to 53 cm (≈ 19 to 21 inches).\r\n\r\nYour baby's skin color\r\nBabies of all ethnicities are born with reddish-purple skin that changes to pinkish-red in a day or so. The pink tint comes from the red blood vessels that are visible through your baby's skin. Because your baby's blood circulation is still maturing, their hands and feet may be bluish for a few days. Babies of darker-skinned parents typically have lighter skin that gains pigment over time. Around 6 months old, your baby's skin will reach its permanent color.\r\n\r\nSoft spots\r\nYour baby's skull isn't one large bone, like an adult's. It starts out as separate bones joined by flexible tissue. After your baby is born, you'll be able to feel the soft spots between the bones, called fontanels, on the top and back of your newborn's head."
                };
            }

            return null;
        }
    }
}

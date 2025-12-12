using GrowingTogetherAPI.Models;

namespace GrowingTogetherAPI.Services
{
    public class UpdateService
    {
        // Return the message for a given week
        public static WeeklyUpdate WeeklyMessage(int weeks)
        {
            if (weeks == 1)
            {
                return new WeeklyUpdate
                {
                    Week = 1,
                    Title = "Week 1",
                    Overview = "You will have your period around this time, and as of right now, there isn't even a baby. This is due to the fact that conception is still a few weeks away. However, that doesn't mean you can disregard this first week. You still need to keep track of dates and undertake some preliminary planning. Your body is getting ready for a possible pregnancy every time you get your period. Your body is undergoing a number of intricate hormonal changes in preparation for fertilisation, which should occur within the next two weeks. For this reason, the countdown to the anticipated due date begins on the first day of a woman's period. It may sound counterintuitive, yet it is common practice to include the first two weeks.",
                    PhysicalChanges = "At week 1 there are no changes to your body as you the first week of pregnancy is usually the week where you will have you last period. The uterus is shedding it’s lining and preparing for a new cycle.",
                    Hints = "If you are trying to conceive, keep track of when your period starts and how long you bleed for. This will help you identify the length of your cycle and when you will most likely conceive. It is also a good idea to start taking prenatal vitamins."
                };
            }
            else if (weeks == 2)
            {
                return new WeeklyUpdate
                {
                    Week = 2,
                    Title = "Week 2",
                    Overview = "Certain vital and intricate processes are taking place in your brain and reproductive organs throughout the second week of your cycle.  This marks the beginning of what may turn out to be a sequence of events that will bring your kid into the world.",
                    PhysicalChanges = "There is an increase in cervical mucus, which is designed to assist the sperm to swim up through the cervix towards the egg. Fertile mucus looks like egg white and is more watery and slippery than usual.\r\nAn increased basal body temperature. A woman’s temperature rises a couple of degrees from her baseline temperature when she is ovulating. Charting your temperature for a couple of months will help you see a pattern developing, which can help you figure out when you are at your most fertile.\r\n",
                    Hints = "If you’re a smoker, quit the habit now. Nicotine can affect fertility and reduce the likelihood of conceiving in some women.\r\nIf you want to conceive, make plans to have some intimate time to have sex with your partner. In our busy lives this can sometimes take some planning and organisation.\r\nDon’t forget you need to start taking pre-natal vitamins that include folic acid. The recommended dose of folic acid in early pregnancy is 500 mcg/day.\r\n"
                };
            }
            else if (weeks == 3)
            {
                return new WeeklyUpdate
                {
                    Week = 3,
                    Title = "Week 3",
                    Overview = "TOnce the fertilised egg or zygote has nestled into the wall of your womb, signals will be sent to your body to produce more oestrogen and progesterone. These and other hormones will help sustain your baby throughout your pregnancy. Some women experience a little bleeding as the embryo implants itself into the womb.\r\nCongratulations, you are now officially pregnant! Being 3 weeks pregnant means that one of your partner’s sperm and one of your eggs have combined and you are in the earliest stages of pregnancy. If, by chance, you have released two eggs and they have both been fertilised, you will be pregnant with non-identical twins. You won’t know it though; all of this activity is going on deep inside one of your fallopian tubes at a tiny, microscopic level.\r\nAt 3 weeks pregnant, you are still a few weeks away from starting to feel the effects that pregnancy hormones will have on your body.\r\n",
                    PhysicalChanges = "It is still too early for you to know that you are pregnant. Although you may be hoping you are and have stopped using contraceptives, it will still be a couple of weeks before you’ll know for certain.\r\nSome women are convinced that they are able to tell as soon as they conceive. They report a strange taste in their mouth, an odd feeling, or a sense that something has happened. Being 3 weeks pregnant is still so early that hormonal changes probably aren’t responsible for symptoms at this stage, but we cannot discount what a lot of women swear to be true.\r\nNature is set up to succeed. You don’t need to be extra careful about physical activity or changing your usual routines. If one of your eggs has been fertilised, it already knows where to go and what it has to do.\r\n",
                    Hints = "If you’re going to the dentist for a check-up, let them know you may be pregnant. X-rays in the early stages of pregnancy are not recommended.\r\nBe aware of any hazards around you. There are risks with some environmental factors such as pesticides and poisons that can have an affect on early cell division in pregnancy.\r\nTry to avoid drinking any alcohol or taking any medication unless it has been especially prescribed for you.\r\nDon’t forget to start taking a pre-natal vitamin with a folic acid supplement included.\r\n"
                };
            }

            else if (weeks == 4)
            {
                return new WeeklyUpdate
                {
                    Week = 1,
                    Title = "Week 4",
                    Overview = "The placenta has started to form by now and will play a vital role in producing specific hormones and in feeding your baby. At this stage, the embryo is smaller than a grain of rice, but each of its cells are already programmed to fulfil a specific function.\r\nIt’s implantation time! This week, the tiny blastocyst has found its way to the womb and is looking for a suitable place to nestle in for the next 36 weeks or so.\r\nImplantation usually happens at around the time you would be expecting your period so many women aren’t surprised when they have a slight bleed in the 4th week. But, if it’s only slight spotting, it could be an implantation bleed and not a regular period.\r\nThe wall of your womb is so engorged with blood at this stage that any disruption can cause a light bleed. Some women say they can actually feel the moment when the blastocyst embeds, and who can say they are wrong?\r\n",
                    PhysicalChanges = "You may feel some lower pelvic cramping and a sensation of “fullness”. You may feel bloated or have more wind than you usually do.\r\nYou could start to feel some nausea, or morning sickness, especially if you haven’t eaten for a while. The smell or thought of some foods may turn you off, even if you usually love them. Coffee, fish, red meat and even pet food can be enough to make you feel you want to vomit.\r\nYour breasts may be tender and your nipples more sensitive. Your breasts may even look fuller and more rounded, especially if your breasts are usually a small size.\r\nYou may want to go to the toilet to wee more often. You don’t seem to be able to hold on for as long as you usually do and only wee small amounts. This is because of the increase in your blood volume and the pressure of your womb pressing down on your bladder.\r\nYou may have some slight spotting from an implantation bleed.\r\n",
                    Hints = "Buy a pregnancy test (or two) from your pharmacy. It is impossible to get a false positive reading, though in the very early stages you can get a false negative. Keep the test – if it is positive, it is a nice memento to hold on to.\r\nMake the first of many antenatal appointments. This will initially be with your GP, who will refer you to a midwife or obstetrician for ongoing care.\r\nAvoid getting overheated and try to stay healthy. An elevated temperature in the early weeks of pregnancy can sometimes carry a risk to the baby as it is forming.\r\n"
                };
            }
            else if (weeks == 5)
            {
                return new WeeklyUpdate
                {
                    Week = 1,
                    Title = "Week 5",
                    Overview = "It is now that a heartbeat can be observed on an ultrasound and the eyes and ears of the embryo are being formed. Small buds of tissue, which will eventually become your baby's limbs, begin appearing on each side.\r\nBy the time you are 5 weeks pregnant, you may be being suspicious that there is something going on. Your period has not arrived when you anticipated it, and you are at least a week overdue.\r\nYou may even begin to feel distinctly different from what you usually do, but could be causing this to be your imagination. If you have not already confirmed that you are pregnant with a urine test, this is the week to do it. Remember that the most effective time to check is with your first wee in the morning, when your pregnancy hormone levels (HCG) will be at their highest.\r\nMany women don't have their initial antenatal appointment until the end of the first trimester. If you go to your doctor or midwife now, they will be able to determine your baby’s due date. You can also check with an online calculator, which will ask you to type in the initial day of your last period and then calculate your EDD (Estimated Date of Delivery). The countdown has officially begun!\r\nAlthough early pregnancy symptoms are generally standard, such as. nausea and wanting to wee a lot more frequently, many women just describe a sensation of feeling strange, as if they are not quite “with it”. Even your partner may have noticed you being more sensitive and moodier than you normally are. Although you don't look any different, you are officially in your 2nd month of pregnancy, with only 7 more remaining!\r\n",
                    PhysicalChanges = "You may be feeling very similar to how you did last week. Don’t worry. Every woman is different and will have her own unique pregnancy experience.\r\nYou could be feeling nauseous; especially when you first wake up in the morning or when it’s been a while since you’ve eaten. You may even get to the point of vomiting or feeling on the verge of it at various times throughout the day.\r\nYou may be feeling faint or lightheaded and need to sit down more. This may be worse if your blood sugar level is low and you don’t have regular meals.\r\nYour sense of smell may be very sensitive and odours you’re not even usually aware of have a powerful effect on your nostrils. Perfumes, food, car fumes, or someone else’s body odour can really be enough to make you feel physically ill.\r\nYou may feel a heavy, full sensation in your womb, similar to the week when your period is due. This is because of the pelvic engorgement and increased blood supply to your womb.\r\nThe placenta and amniotic sac are still forming at 5 weeks pregnant. They will help to protect your baby, feed and nourish it, as well as provide all the essential factors to help support it to term. This is all going on in your womb and will account for the sensation of fullness you could be feeling.\r\nYour breasts may feel more heavy and sensitive than usual. You might not be able to lie on your tummy like you usually do to go to sleep because your breasts are so tender.\r\n",
                    Hints = "Remember to take your pre-natal vitamins every day. Week 5 is when your baby’s neural tube (brain and spinal cord) is open, but by next week it will close.\r\nAvoid taking any medication unless they are absolutely necessary and your doctor or pharmacist has given you the okay. Some drugs are harmful to embryonic development.\r\nTry to rest when you can. You may be feeling extremely tired and the best way to deal with this is to sleep and take it easy, if possible.\r\n"
                };
            }
            else if (weeks == 6)
            {
                return new WeeklyUpdate
                {
                    Week = 1,
                    Title = "Week 6",
                    Overview = "By the end of each menstrual period, your body prepares to release another egg in around a fortnight’s time. The lining of your womb will build up in readiness to nurture the egg in case it becomes fertilised. If this doesn’t happen, the lining will be shed with your next period."
                };
            }
            else if (weeks == 7)
            {
                return new WeeklyUpdate
                {
                    Week = 1,
                    Title = "Week 1 - Menstruation",
                    Overview = "By the end of each menstrual period, your body prepares to release another egg in around a fortnight’s time. The lining of your womb will build up in readiness to nurture the egg in case it becomes fertilised. If this doesn’t happen, the lining will be shed with your next period."
                };
            }
            else if (weeks == 8)
            {
                return new WeeklyUpdate
                {
                    Week = 1,
                    Title = "Week 1 - Menstruation",
                    Overview = "By the end of each menstrual period, your body prepares to release another egg in around a fortnight’s time. The lining of your womb will build up in readiness to nurture the egg in case it becomes fertilised. If this doesn’t happen, the lining will be shed with your next period."
                };
            }
            else if (weeks == 9)
            {
                return new WeeklyUpdate
                {
                    Week = 1,
                    Title = "Week 1 - Menstruation",
                    Overview = "By the end of each menstrual period, your body prepares to release another egg in around a fortnight’s time. The lining of your womb will build up in readiness to nurture the egg in case it becomes fertilised. If this doesn’t happen, the lining will be shed with your next period."
                };
            }
            else if (weeks == 10)
            {
                return new WeeklyUpdate
                {
                    Week = 1,
                    Title = "Week 1 - Menstruation",
                    Overview = "By the end of each menstrual period, your body prepares to release another egg in around a fortnight’s time. The lining of your womb will build up in readiness to nurture the egg in case it becomes fertilised. If this doesn’t happen, the lining will be shed with your next period."
                };
            }
            else if (weeks == 11)
            {
                return new WeeklyUpdate
                {
                    Week = 1,
                    Title = "Week 1 - Menstruation",
                    Overview = "By the end of each menstrual period, your body prepares to release another egg in around a fortnight’s time. The lining of your womb will build up in readiness to nurture the egg in case it becomes fertilised. If this doesn’t happen, the lining will be shed with your next period."
                };
            }
            else if (weeks == 12)
            {
                return new WeeklyUpdate
                {
                    Week = 1,
                    Title = "Week 1 - Menstruation",
                    Overview = "By the end of each menstrual period, your body prepares to release another egg in around a fortnight’s time. The lining of your womb will build up in readiness to nurture the egg in case it becomes fertilised. If this doesn’t happen, the lining will be shed with your next period."
                };
            }
            else if (weeks == 13)
            {
                return new WeeklyUpdate
                {
                    Week = 1,
                    Title = "Week 1 - Menstruation",
                    Overview = "By the end of each menstrual period, your body prepares to release another egg in around a fortnight’s time. The lining of your womb will build up in readiness to nurture the egg in case it becomes fertilised. If this doesn’t happen, the lining will be shed with your next period."
                };
            }
            else if (weeks == 14)
            {
                return new WeeklyUpdate
                {
                    Week = 1,
                    Title = "Week 1 - Menstruation",
                    Overview = "By the end of each menstrual period, your body prepares to release another egg in around a fortnight’s time. The lining of your womb will build up in readiness to nurture the egg in case it becomes fertilised. If this doesn’t happen, the lining will be shed with your next period."
                };
            }
            return null;
        }

        public static string dailyMessage(int days)
        {
            return null;
        }
    }
}

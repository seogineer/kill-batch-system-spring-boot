package com.system.batch.config;

import com.system.batch.parameter.SystemInfiltrationParameters;
import com.system.batch.valid.SystemDestructionValidator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.converter.JobParametersConverter;
import org.springframework.batch.core.converter.JsonJobParametersConverter;
import org.springframework.batch.core.job.DefaultJobParametersValidator;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Configuration
public class SystemTerminatorConfig {

    /**
     * JobParametersValidator 직접 구현 방식
     */
//    @Bean
//    public Job systemDestructionJob(
//            JobRepository jobRepository,
//            Step systemDestructionStep,
//            SystemDestructionValidator validator
//    ) {
//        return new JobBuilder("systemDestructionJob", jobRepository)
//                .validator(validator)
//                .start(systemDestructionStep)
//                .build();
//    }

    /**
     * DefaultJobParametersValidator 기본 구현체 사용 방식
     * 단순 파라미터의 존재 여부만 확인
     */
//    @Bean
//    public Job systemDestructionJob(
//            JobRepository jobRepository,
//            Step systemDestructionStep
//    ) {
//        return new JobBuilder("systemDestructionJob", jobRepository)
//                .validator(new DefaultJobParametersValidator(
//                        new String[]{"destructionPower"},  // 필수 파라미터
//                        new String[]{"targetSystem"}       // 선택적 파라미터
//                ))
//                .start(systemDestructionStep)
//                .build();
//    }

    @Bean
    public Job processTerminatorJob(JobRepository jobRepository, Step terminationStep) {
        return new JobBuilder("processTerminatorJob", jobRepository)
                .start(terminationStep)
                .build();
    }

    @Bean
    public Step terminationStep(JobRepository jobRepository, PlatformTransactionManager transactionManager, Tasklet terminatorTasklet) {
        return new StepBuilder("terminationStep", jobRepository)
                .tasklet(terminatorTasklet, transactionManager)
                .build();
    }

    /**
     * 기본 데이터 타입 파라미터 전달
     * @Value를 사용해 잡 파라미터를 전달받으려면 @StepScope 어노테이션을 선언해야 한다.
     * ./gradlew bootRun --args='--spring.batch.job.name=processTerminatorJob terminatorId=KILL-9,java.lang.String targetCount=5,java.lang.Integer'
     */
//    @Bean
//    @StepScope
//    public Tasklet terminatorTasklet(
//            @Value("#{jobParameters['terminatorId']}") String terminatorId,
//            @Value("#{jobParameters['targetCount']}") Integer targetCount
//    ) {
//        return (contribution, chunkContext) -> {
//            log.info("시스템 종결자 정보:");
//            log.info("ID: {}", terminatorId);
//            log.info("제거 대상 수: {}", targetCount);
//            log.info("⚡ SYSTEM TERMINATOR {} 작전을 개시합니다.", terminatorId);
//            log.info("☠️ {}개의 프로세스를 종료합니다.", targetCount);
//
//            for (int i = 1; i <= targetCount; i++) {
//                log.info("💀 프로세스 {} 종료 완료!", i);
//            }
//
//            log.info("🎯 임무 완료: 모든 대상 프로세스가 종료되었습니다.");
//            return RepeatStatus.FINISHED;
//        };
//    }

    /**
     * 날짜와 시간 파라미터 전달
     * ./gradlew bootRun --args='--spring.batch.job.name=processTerminatorJob executionDate=2024-01-01,java.time.LocalDate startTime=2024-01-01T14:30:00,java.time.LocalDateTime'
     */
//    @Bean
//    @StepScope
//    public Tasklet terminatorTasklet(
//            @Value("#{jobParameters['executionDate']}") LocalDate executionDate,
//            @Value("#{jobParameters['startTime']}") LocalDateTime startTime
//    ) {
//        return (contribution, chunkContext) -> {
//            log.info("시스템 처형 정보:");
//            log.info("처형 예정일: {}", executionDate.format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일")));
//            log.info("작전 개시 시각: {}", startTime.format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 HH시 mm분 ss초")));
//            log.info("⚡ {}에 예정된 시스템 정리 작전을 개시합니다.", executionDate);
//            log.info("💀 작전 시작 시각: {}", startTime);
//
//            LocalDateTime currentTime = startTime;
//            for (int i = 1; i <= 3; i++) {
//                currentTime = currentTime.plusHours(1);
//                log.info("☠️ 시스템 정리 {}시간 경과... 현재 시각:{}", i, currentTime.format(DateTimeFormatter.ofPattern("HH시 mm분")));
//            }
//
//            log.info("🎯 임무 완료: 모든 대상 시스템이 성공적으로 제거되었습니다.");
//            log.info("⚡ 작전 종료 시각: {}", currentTime.format(DateTimeFormatter.ofPattern("yyyy년 MM월 dd일 HH시 mm분 ss초")));
//
//
//            return RepeatStatus.FINISHED;
//        };
//    }

    /**
     * 열거형(Enum) 파라미터 전달
     * ./gradlew bootRun --args='--spring.batch.job.name=processTerminatorJob questDifficulty=HARD,com.system.batch.config.SystemTerminatorConfig$QuestDifficulty'
     */
//    public enum QuestDifficulty { EASY, NORMAL, HARD, EXTREME }
//
//    @Bean
//    @StepScope
//    public Tasklet terminatorTasklet(
//            @Value("#{jobParameters['questDifficulty']}") QuestDifficulty questDifficulty
//    ) {
//        return (contribution, chunkContext) -> {
//            log.info("⚔️ 시스템 침투 작전 개시!");
//            log.info("임무 난이도: {}", questDifficulty);
//            // 난이도에 따른 보상 계산
//            int baseReward = 100;
//            int rewardMultiplier = switch (questDifficulty) {
//                case EASY -> 1;
//                case NORMAL -> 2;
//                case HARD -> 3;
//                case EXTREME -> 5;
//            };
//            int totalReward = baseReward * rewardMultiplier;
//            log.info("💥 시스템 해킹 진행 중...");
//            log.info("🏆 시스템 장악 완료!");
//            log.info("💰 획득한 시스템 리소스: {} 메가바이트", totalReward);
//            return RepeatStatus.FINISHED;
//        };
//    }

    /**
     * POJO를 활용한 Job 파라미터 주입
     * ./gradlew bootRun --args='--spring.batch.job.name=processTerminatorJob missionName=안산_데이터센터_침투,java.lang.String operationCommander=KILL-9 securityLevel=3,java.lang.Integer,false'
     */
//    @Bean
//    public Tasklet terminatorTasklet(SystemInfiltrationParameters infiltrationParams) {
//        return (contribution, chunkContext) -> {
//            log.info("⚔️ 시스템 침투 작전 초기화!");
//            log.info("임무 코드네임: {}", infiltrationParams.getMissionName());
//            log.info("보안 레벨: {}", infiltrationParams.getSecurityLevel());
//            log.info("작전 지휘관: {}", infiltrationParams.getOperationCommander());
//
//            // 보안 레벨에 따른 침투 난이도 계산
//            int baseInfiltrationTime = 60; // 기본 침투 시간 (분)
//            int infiltrationMultiplier = switch (infiltrationParams.getSecurityLevel()) {
//                case 1 -> 1; // 저보안
//                case 2 -> 2; // 중보안
//                case 3 -> 4; // 고보안
//                case 4 -> 8; // 최고 보안
//                default -> 1;
//            };
//
//            int totalInfiltrationTime = baseInfiltrationTime * infiltrationMultiplier;
//
//            log.info("💥 시스템 해킹 난이도 분석 중...");
//            log.info("🕒 예상 침투 시간: {}분", totalInfiltrationTime);
//            log.info("🏆 시스템 장악 준비 완료!");
//
//            return RepeatStatus.FINISHED;
//        };
//    }

    /**
     * JobParameter의 JSON 기반 표기법
     * ./gradlew bootRun --args="--spring.batch.job.name=processTerminatorJob infiltrationTargets='{\"value\":\"판교서버실,안산데이터센터\",\"type\":\"java.lang.String\"}'"
     */
//    @Bean
//    public JobParametersConverter jobParametersConverter() {
//        return new JsonJobParametersConverter();
//    }
//
//    @Bean
//    @StepScope
//    public Tasklet terminatorTasklet(
//            @Value("#{jobParameters['infiltrationTargets']}") String infiltrationTargets
//    ) {
//        return (contribution, chunkContext) -> {
//            String[] targets = infiltrationTargets.split(",");
//
//            log.info("⚡ 침투 작전 개시");
//            log.info("첫 번째 타겟: {} 침투 시작", targets[0]);
//            log.info("마지막 타겟: {} 에서 집결", targets[1]);
//            log.info("🎯 임무 전달 완료");
//
//            return RepeatStatus.FINISHED;
//        };
//    }

}

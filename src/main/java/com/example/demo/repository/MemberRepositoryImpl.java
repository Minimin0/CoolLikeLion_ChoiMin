package com.example.demo.repository;

import com.example.demo.domain.Member;
import com.example.demo.enums.RoleType;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

// 로그를 찍을 수 있게 해주는 Lombok 어노테이션
// 예: log.info(), log.error() 사용 가능
@Slf4j

// 이 클래스가 Repository 역할이라는 것을 Spring에게 알려준다.
// Repository는 쉽게 말해서 "회원 정보를 보관하는 창고 관리자"이다.
//@Repository
public class MemberRepositoryImpl implements MemberRepository {

    // ObjectMapper는 Java 객체를 JSON 파일로 바꾸거나,
    // JSON 파일을 Java 객체로 바꿔주는 도구이다.
    // 쉽게 말하면 "회원 정보 카드(Member)를 JSON 문서로 번역해주는 번역기"이다.
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 회원 데이터를 저장할 폴더 이름
    // data 폴더 안에 회원 정보 파일을 저장한다.
    private static final String DATA_DIRECTORY = "data";

    // 실제 회원 정보가 저장될 JSON 파일 경로
    // DB 대신 members.json 파일을 사용하는 구조이다.
    private static final String DATA_FILE_PATH = "data/members.json";

    // 회원 정보를 메모리에 저장하는 공간
    // Long은 회원 번호(id), Member는 회원 정보 카드이다.
    // 예: 1번 회원 → Member 객체
    //
    // ConcurrentHashMap은 여러 요청이 동시에 들어와도 비교적 안전하게 사용할 수 있는 Map이다.
    private final Map<Long, Member> store = new ConcurrentHashMap<>();

    // 회원 번호를 자동으로 1씩 증가시키기 위한 변수
    // 회원가입할 때 1번, 2번, 3번처럼 id를 만들어준다.
    //
    // AtomicLong은 동시에 여러 요청이 들어와도 숫자가 꼬이지 않도록 도와준다.
    private final AtomicLong sequence = new AtomicLong(0L);

    // MemberRepositoryImpl 객체가 만들어질 때 자동으로 실행되는 생성자
    // 서버가 시작되면 members.json 파일에 있던 회원 정보를 메모리로 불러온다.
    public MemberRepositoryImpl() {
        loadDataFromFile();
    }

    // 파일에 있던 회원 목록을 메모리로 불러오는 메서드
    // 쉽게 말하면, 창고 문을 열자마자 기존 회원 정보 파일을 꺼내서
    // 프로그램이 사용할 수 있는 store에 다시 채워 넣는 작업이다.
    private void loadDataFromFile() {
        try {
            // data 폴더를 File 객체로 만든다.
            File directory = new File(DATA_DIRECTORY);

            // data 폴더가 없다면 새로 만든다.
            // 회원 정보를 저장할 창고 폴더가 없으면 창고부터 만드는 것과 같다.
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // members.json 파일을 File 객체로 만든다.
            File file = new File(DATA_FILE_PATH);

            // 파일이 없거나, 파일은 있지만 내용이 비어 있으면 불러올 데이터가 없다.
            // 그래서 새로 시작한다.
            if (!file.exists() || file.length() == 0) {
                log.info("기존 데이터 파일이 없어 새로 시작합니다.");
                return;
            }

            // members.json 파일 안에 있는 JSON 데이터를 읽어서
            // List<Member> 형태로 바꾼다.
            // 즉, JSON 문서를 회원 정보 카드 목록으로 번역하는 과정이다.
            List<Member> members = objectMapper.readValue(
                    file,
                    new TypeReference<List<Member>>() {}
            );

            // 파일에서 읽어온 회원 목록을 하나씩 꺼낸다.
            for (Member member : members) {

                // 회원 id가 없으면 정상적인 회원 정보가 아니므로 건너뛴다.
                if (member.getId() == null) {
                    continue;
                }

                // store에 회원 정보를 저장한다.
                // key는 회원 id, value는 회원 정보 카드(Member)이다.
                store.put(member.getId(), member);

                // 현재 회원 id가 sequence보다 크면 sequence 값을 그 id로 맞춘다.
                // 그래야 서버를 다시 켜도 새 회원 id가 기존 회원 id와 겹치지 않는다.
                //
                // 예: 파일에 5번 회원까지 있으면 sequence를 5로 맞춰두고,
                // 다음 회원가입 때 6번부터 시작하게 한다.
                if (member.getId() > sequence.get()) {
                    sequence.set(member.getId());
                }
            }

            // 회원 데이터가 몇 명 로드되었는지 로그로 출력한다.
            log.info("회원 데이터 로드 완료: {}명", members.size());

        } catch (Exception e) {
            // 파일을 읽는 중 문제가 생기면 에러 로그를 남긴다.
            log.error("회원 데이터 로드 실패", e);

            // 데이터를 불러오지 못하면 프로그램 흐름에 큰 문제가 생기므로 예외를 발생시킨다.
            throw new RuntimeException("데이터 로드 실패", e);
        }
    }

    // 메모리에 있는 회원 정보를 JSON 파일에 저장하는 메서드
    // 현재 이 프로젝트에서는 실제 DB 대신 members.json 파일을 사용한다.
    //
    // 쉽게 말하면, 창고 관리자 Repository가
    // 메모리에 있는 회원 정보 카드를 파일 창고에 저장하는 작업이다.
    private void saveDataToFile() {
        try {
            // data 폴더를 File 객체로 만든다.
            File directory = new File(DATA_DIRECTORY);

            // data 폴더가 없으면 새로 만든다.
            if (!directory.exists()) {
                directory.mkdirs();
            }

            // store 안에 있는 회원 정보들을 List로 바꾼다.
            // JSON 파일에는 Map보다 List 형태로 저장하는 것이 보기 쉽다.
            List<Member> members = new ArrayList<>(store.values());

            // 회원 목록을 members.json 파일에 저장한다.
            // writerWithDefaultPrettyPrinter()는 JSON 파일을 보기 좋게 정렬해서 저장해준다.
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(new File(DATA_FILE_PATH), members);

        } catch (Exception e) {
            // 파일 저장 중 문제가 생기면 에러 로그를 남긴다.
            log.error("회원 데이터 저장 실패", e);

            // 저장 실패는 중요한 문제이므로 예외를 발생시킨다.
            throw new RuntimeException("데이터 저장 실패", e);
        }
    }

    // 회원 정보를 저장하는 메서드
    // 회원가입으로 새 회원을 저장하거나,
    // 기존 회원 정보를 수정할 때도 사용된다.
    @Override
    public void save(Member member) {

        // member의 id가 null이면 아직 저장된 적 없는 신규 회원이라는 뜻이다.
        // 즉, 새 회원 정보 카드에 번호표가 아직 없는 상태이다.
        if (member.getId() == null) {

            // sequence 값을 1 증가시켜서 새로운 회원 번호를 만든다.
            Long newId = sequence.incrementAndGet();

            // 새로 만든 id를 회원 정보 카드에 붙여준다.
            member.setId(newId);

            // store에 새 회원 정보를 저장한다.
            // key는 새 회원 번호, value는 회원 정보 카드이다.
            store.put(newId, member);

        } else {
            // id가 이미 있다면 기존 회원이라는 뜻이다.
            // 같은 id 위치에 다시 저장해서 회원 정보를 수정한다.
            store.put(member.getId(), member);
        }

        // 메모리에만 저장하면 서버를 끄면 데이터가 사라진다.
        // 그래서 저장이 끝난 후 JSON 파일에도 저장한다.
        saveDataToFile();
    }

    // id로 회원 한 명을 찾는 메서드
    // 예: 3번 회원 정보 카드를 창고에서 꺼내는 것과 같다.
    @Override
    public Member findById(Long id) {
        return store.get(id);
    }

    // 모든 회원 목록을 조회하는 메서드
    // store 안에 있는 모든 회원 정보 카드를 List로 만들어서 반환한다.
    @Override
    public List<Member> findAll() {
        return new ArrayList<>(store.values());
    }

    // id로 회원을 삭제하는 메서드
    // 예: 3번 회원 정보 카드를 창고에서 제거하는 것과 같다.
    @Override
    public void remove(Long id) {

        // 메모리 저장소에서 해당 id의 회원을 삭제한다.
        store.remove(id);

        // 삭제된 내용도 JSON 파일에 반영해야 한다.
        // 그래야 서버를 다시 켰을 때 삭제된 회원이 다시 살아나지 않는다.
        saveDataToFile();
    }

    // userId로 회원을 찾는 메서드
    // 로그인할 때 주로 필요하다.
    // 예: "hong123"이라는 아이디를 가진 회원 정보 카드를 찾는다.
    @Override
    public Member findByUserId(String userId) {
        return store.values().stream()

                // store에 있는 회원들 중에서 userId가 같은 회원만 찾는다.
                .filter(member -> member.getUserId().equals(userId))

                // 조건에 맞는 회원이 있으면 아무거나 하나 가져온다.
                .findAny()

                // 조건에 맞는 회원이 없으면 null을 반환한다.
                .orElse(null);
    }

    // 회원의 권한을 변경하는 메서드
    // 예: MEMBER였던 회원을 ADMIN으로 승격시킨다.
    @Override
    public Member updateRole(Long id, RoleType roleType) {

        // 권한을 바꿀 회원을 먼저 찾는다.
        Member member = store.get(id);

        // 회원이 없으면 바꿀 대상도 없으므로 null을 반환한다.
        if (member == null) {
            return null;
        }

        // 회원 정보 카드의 권한 칸을 새 값으로 바꾼다.
        member.setRoleType(roleType);

        // 변경된 내용을 파일에도 반영한다.
        saveDataToFile();

        return member;
    }
}
using UnityEngine;

namespace StickemUp.Player
{
    [RequireComponent(typeof(Rigidbody2D))]
    public class PlayerController2D : MonoBehaviour
    {
        [SerializeField] private float moveSpeed = 5f;
        [SerializeField] private float jumpForce = 7f;
        [SerializeField] private bool useLegacyInput = true;

        private Rigidbody2D body;
        private float externalMoveInput;
        private float movementInput;
        private bool jumpRequested;
        private bool isGrounded;

        private void Awake()
        {
            body = GetComponent<Rigidbody2D>();
        }

        private void Update()
        {
            movementInput = useLegacyInput ? ReadLegacyMovementInput() : externalMoveInput;

            if (useLegacyInput && Input.GetKeyDown(KeyCode.Space))
            {
                jumpRequested = true;
            }

            if (movementInput > 0.01f)
            {
                SetFacing(true);
            }
            else if (movementInput < -0.01f)
            {
                SetFacing(false);
            }
        }

        private void FixedUpdate()
        {
            if (body == null)
            {
                return;
            }

            Vector2 velocity = body.linearVelocity;
            velocity.x = movementInput * moveSpeed;

            if (jumpRequested && isGrounded)
            {
                velocity.y = jumpForce;
                isGrounded = false;
            }

            body.linearVelocity = velocity;
            jumpRequested = false;
        }

        public void SetMoveInput(float value)
        {
            externalMoveInput = Mathf.Clamp(value, -1f, 1f);
            useLegacyInput = false;
        }

        public void ClearMoveInput()
        {
            externalMoveInput = 0f;
        }

        private float ReadLegacyMovementInput()
        {
            float horizontal = Input.GetAxisRaw("Horizontal");

            if (Mathf.Abs(horizontal) > 0.01f)
            {
                return Mathf.Clamp(horizontal, -1f, 1f);
            }

            if (Input.GetKey(KeyCode.A) || Input.GetKey(KeyCode.LeftArrow))
            {
                return -1f;
            }

            if (Input.GetKey(KeyCode.D) || Input.GetKey(KeyCode.RightArrow))
            {
                return 1f;
            }

            return 0f;
        }

        private void OnCollisionStay2D(Collision2D collision)
        {
            if (collision.contacts == null)
            {
                return;
            }

            for (int i = 0; i < collision.contactCount; i++)
            {
                if (collision.GetContact(i).normal.y > 0.5f)
                {
                    isGrounded = true;
                    return;
                }
            }
        }

        private void OnCollisionExit2D(Collision2D collision)
        {
            isGrounded = false;
        }

        private void SetFacing(bool faceRight)
        {
            Vector3 scale = transform.localScale;
            float xScale = Mathf.Abs(scale.x);
            scale.x = faceRight ? xScale : -xScale;
            transform.localScale = scale;
        }
    }
}

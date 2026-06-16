using UnityEngine;

namespace StickemUp.Player
{
    [RequireComponent(typeof(Rigidbody2D))]
    public class PlayerController2D : MonoBehaviour
    {
        [SerializeField] private float moveSpeed = 5f;
        [SerializeField] private bool useLegacyInput = true;

        private Rigidbody2D body;
        private float externalMoveInput;
        private float movementInput;

        private void Awake()
        {
            body = GetComponent<Rigidbody2D>();
        }

        private void Update()
        {
            movementInput = useLegacyInput ? Input.GetAxisRaw("Horizontal") : externalMoveInput;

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

            Vector2 velocity = body.velocity;
            velocity.x = movementInput * moveSpeed;
            body.velocity = velocity;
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

        private void SetFacing(bool faceRight)
        {
            Vector3 scale = transform.localScale;
            float xScale = Mathf.Abs(scale.x);
            scale.x = faceRight ? xScale : -xScale;
            transform.localScale = scale;
        }
    }
}
